# Issue 1 — Setup: Infraestrutura de serialização e bulk operations

## Objetivo

Preparar a base do projeto para suportar a feature de backup: adicionar kotlinx.serialization, anotação @Serializable em WordEntity, e métodos de bulk insert no DAO/Repository.

## Tarefas

- [ ] Adicionar plugin `kotlinx.serialization` no `build.gradle.kts` (app level)
- [ ] Adicionar dependência `kotlinx-serialization-json` no `build.gradle.kts`
- [ ] Adicionar `@Serializable` em `WordEntity`
- [ ] Adicionar `insertAll(words: List<WordEntity>)` com `OnConflictStrategy.REPLACE` em `WordDao`
- [ ] Adicionar `upsertAll(words: List<Word>)` em `WordRepository`

## Dependências

Nenhuma — é o primeiro passo.

## Critério de Aceite

- O projeto compila sem erros após as mudanças (`./gradlew classes`)
- `WordEntity` é serializable
- `WordDao.insertAll()` funciona com bulk insert
- `WordRepository.upsertAll()` persiste uma lista de palavras corretamente