# Supabase Todos Android

Aplicativo Android criado em Kotlin com Jetpack Compose para exemplificar o uso das APIs do Supabase, usando o SDK `supabase-kt`.

O app se conecta a um projeto Supabase, lê registros da tabela `todos` e permite criar, editar e excluir tarefas usando a API PostgREST.

## Funcionalidades

- Listar tarefas cadastradas no Supabase.
- Adicionar uma nova tarefa.
- Editar o nome de uma tarefa existente.
- Excluir uma tarefa.
- Exibir estados de carregamento, lista vazia e erro.
- Separar a tela Compose da camada de acesso ao Supabase.

## Tecnologias

- Kotlin
- Android
- Jetpack Compose
- Material 3
- Kotlin Serialization
- Ktor Android Client
- Supabase Kotlin SDK
- Supabase PostgREST

## Estrutura do projeto

```text
.
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/example/supabasetodos/
│       │   ├── MainActivity.kt
│       │   ├── SupabaseClientProvider.kt
│       │   ├── TodoItem.kt
│       │   └── TodoRepository.kt
│       └── res/values/
│           ├── strings.xml
│           └── styles.xml
├── build.gradle.kts
├── gradle.properties
├── settings.gradle.kts
├── local.properties
└── README.md
```

## Arquivos principais

### `MainActivity.kt`

Contem a interface da aplicação em Jetpack Compose.

Responsabilidades:

- Renderizar o titulo da aplicação.
- Renderizar o campo para cadastrar tarefas.
- Renderizar a lista de tarefas.
- Acionar as operações de adicionar, editar, excluir e recarregar.
- Mostrar mensagens de erro quando uma chamada ao Supabase falha.

### `SupabaseClientProvider.kt`

Centraliza a criação do cliente Supabase:

```kotlin
val client = createSupabaseClient(
    supabaseUrl = BuildConfig.SUPABASE_URL,
    supabaseKey = BuildConfig.SUPABASE_PUBLISHABLE_KEY,
) {
    install(Postgrest)
}
```

O app usa `BuildConfig` para ler a URL e a chave publicavel a partir do `local.properties`.

### `TodoItem.kt`

Define os modelos serializaveis usados nas chamadas de API:

```kotlin
@Serializable
data class TodoItem(
    val id: Int,
    val name: String,
)

@Serializable
data class TodoInsert(
    val name: String,
)
```

### `TodoRepository.kt`

Camada responsavel por falar com a API do Supabase.

Operacoes implementadas:

```kotlin
suspend fun listTodos(): List<TodoItem>
suspend fun addTodo(name: String)
suspend fun renameTodo(id: Int, name: String)
suspend fun deleteTodo(id: Int)
```

Exemplo de listagem:

```kotlin
supabase.postgrest["todos"]
    .select()
    .decodeList<TodoItem>()
```

## Dependencias principais

As dependencias ficam em `app/build.gradle.kts`.

```kotlin
implementation("io.github.jan-tennert.supabase:supabase-kt:3.5.0")
implementation("io.github.jan-tennert.supabase:postgrest-kt:3.5.0")
implementation("io.ktor:ktor-client-android:3.4.2")
implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.10.0")
```

Tambem sao usados:

```kotlin
implementation("androidx.activity:activity-compose:1.9.3")
implementation("androidx.compose.material3:material3")
implementation("androidx.compose.ui:ui")
```

## Configuracao do Supabase

Crie ou edite o arquivo `local.properties` no diretorio raiz do projeto.

Exemplo:

```properties
SUPABASE_URL=https://seu-projeto.supabase.co
SUPABASE_PUBLISHABLE_KEY=sua_chave_publicavel
sdk.dir=C\:\\Users\\SeuUsuario\\AppData\\Local\\Android\\Sdk
```

Observacao: `local.properties` esta no `.gitignore`, pois contem configuracoes locais da maquina e credenciais publicaveis do projeto.

## Banco de dados esperado

O app espera uma tabela chamada `todos` no schema `public`, com as colunas:

- `id`: identificador numerico.
- `name`: nome da tarefa.

SQL sugerido para criar a tabela:

```sql
create table if not exists public.todos (
  id bigint generated always as identity primary key,
  name text not null
);
```

## Row Level Security

Como a tabela esta no schema `public`, habilite RLS:

```sql
alter table public.todos enable row level security;
```

Para este app de exemplo, as policies abaixo permitem acesso anonimo completo. Use apenas para estudo, prototipos ou ambientes controlados.

```sql
create policy "anon can read todos"
on public.todos
for select
to anon
using (true);

create policy "anon can insert todos"
on public.todos
for insert
to anon
with check (true);

create policy "anon can update todos"
on public.todos
for update
to anon
using (true)
with check (true);

create policy "anon can delete todos"
on public.todos
for delete
to anon
using (true);
```

Para uma aplicacao real, use Supabase Auth e policies baseadas no usuario autenticado.

## Dados de exemplo

Opcionalmente, insira uma tarefa inicial:

```sql
insert into public.todos (name)
values ('Teste de api');
```

## Como abrir no Android Studio

1. Abra o Android Studio.
2. Escolha `Open`.
3. Selecione o diretorio raiz deste projeto.
4. Aguarde a sincronizacao do Gradle.
5. Rode o app em um emulador ou dispositivo Android.

## Como compilar pelo terminal

No PowerShell, a partir do diretorio raiz:

```powershell
.\gradlew.bat assembleDebug
```

Se o terminal estiver usando Java 8, configure o JDK do Android Studio antes:

```powershell
$env:JAVA_HOME='C:\AndroidStudio\jbr'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
.\gradlew.bat assembleDebug
```

O APK debug sera gerado em:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Permissoes Android

O app precisa de internet para acessar o Supabase.

Em `AndroidManifest.xml`:

```xml
<uses-permission android:name="android.permission.INTERNET" />
```

## Fluxo de funcionamento

1. `MainActivity` inicia a tela Compose.
2. `TodoList` chama `repository.listTodos()` no carregamento inicial.
3. `TodoRepository` usa `SupabaseClientProvider.client`.
4. O cliente Supabase envia a requisicao para `public.todos`.
5. A resposta JSON e convertida para `List<TodoItem>`.
6. A interface atualiza a lista na tela.

## Operacoes Supabase usadas

### Select

```kotlin
supabase.postgrest["todos"]
    .select()
    .decodeList<TodoItem>()
```

### Insert

```kotlin
supabase.postgrest["todos"]
    .insert(TodoInsert(name = name.trim()))
```

### Update

```kotlin
supabase.postgrest["todos"].update(
    {
        set("name", name.trim())
    }
) {
    filter {
        eq("id", id)
    }
}
```

### Delete

```kotlin
supabase.postgrest["todos"].delete {
    filter {
        eq("id", id)
    }
}
```

## Solucao de problemas

### Erro: `Expected start of the array '[' ... EOF`

Esse erro normalmente aparece quando o app tenta decodificar uma resposta vazia como JSON.

Neste projeto, a correcao foi evitar `decodeSingle()` em operacoes como `insert`, `update` e `delete` quando o app nao precisa do corpo de resposta. A lista e recarregada depois da operacao.

### A lista aparece vazia

Verifique:

- Se a tabela `todos` existe.
- Se existem registros na tabela.
- Se a policy de `select` para `anon` foi criada.
- Se `SUPABASE_URL` e `SUPABASE_PUBLISHABLE_KEY` estao corretos.

### Erro de permissao no Supabase

Verifique as policies RLS. Para leitura anonima, precisa existir uma policy parecida com:

```sql
create policy "anon can read todos"
on public.todos
for select
to anon
using (true);
```

### Erro de build com Java 8

Use um JDK mais recente. Neste projeto, a build foi validada com o JDK 21 incluso no Android Studio:

```powershell
$env:JAVA_HOME='C:\AndroidStudio\jbr'
```

### Erro de AndroidX

Confirme que `gradle.properties` contem:

```properties
android.useAndroidX=true
```

## Build validada

O projeto foi compilado com sucesso usando:

```powershell
.\gradlew.bat assembleDebug
```

Resultado esperado:

```text
BUILD SUCCESSFUL
```

## Observacoes de seguranca

- A chave `sb_publishable_...` pode ser usada em clientes publicos.
- Nunca coloque uma chave `service_role` em um app Android.
- Para producao, use autenticacao de usuarios e policies RLS restritivas.
- Evite liberar `insert`, `update` e `delete` para `anon` fora de exemplos didaticos.

## Referencias

- Supabase Kotlin Quickstart: https://supabase.com/docs/guides/getting-started/quickstarts/kotlin
- Supabase Kotlin Select: https://supabase.com/docs/reference/kotlin/select
- Supabase Kotlin Insert: https://supabase.com/docs/reference/kotlin/insert
- Supabase Kotlin Filters: https://supabase.com/docs/reference/kotlin/using-filters
- Supabase Kotlin SDK: https://github.com/supabase-community/supabase-kt
