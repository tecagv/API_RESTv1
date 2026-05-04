# Unifaveni - Centro Universitário Faveni
- Exemplo de uso de API Rest
- Banco de dados Supabase.com
- Código para uso educacional

Aplicativo Android em Kotlin com Jetpack Compose para exemplificar o uso da API PostgREST do Supabase.

## O que o app demonstra

- Inicializar o cliente com `createSupabaseClient`.
- Instalar o módulo `Postgrest`.
- Buscar registros com `select().decodeList<T>()`.
- Inserir registros com `insert()`.
- Atualizar registros com `update()` e filtro.
- Excluir registros com `delete()` e filtro.

## Dependência principal

```kotlin
implementation("io.github.jan-tennert.supabase:supabase-kt:3.5.0")
implementation("io.github.jan-tennert.supabase:postgrest-kt:3.5.0")
implementation("io.ktor:ktor-client-android:3.4.2")
```

## Configuração do Supabase

As credenciais ficam em `local.properties`:

```properties
SUPABASE_URL=https://wtflgmegnawaxkvnyghj.supabase.co
SUPABASE_PUBLISHABLE_KEY=sb_publishable_-sJ7kdejUanxB8wkVN43PQ_p2DxLMBR
```

## Tabela esperada

Execute no SQL Editor do Supabase se a tabela `todos` ainda não existir:

```sql
create table if not exists public.todos (
  id bigint generated always as identity primary key,
  name text not null
);

alter table public.todos enable row level security;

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

## Como rodar

Abra esta pasta no Android Studio, aguarde o Gradle sincronizar e rode o app em um emulador ou dispositivo Android.
