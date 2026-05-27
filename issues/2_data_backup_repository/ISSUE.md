# Issue 2 — Data Layer: BackupRepository + BackupSerializer

## Objetivo

Implementar toda a lógica de dados para export e import do vocabulário via JSON.

## Modelo de Dados (JSON)

```json
{
  "version": 1,
  "exportedAt": 1746883200000,
  "words": [
    {
      "id": "550e8400-e29b-41d4-a716-446655440000",
      "word": "gato",
      "translation": "猫",
      "examples": "O gato dorme.\nO gato é fofo.",
      "weight": 20,
      "createdAt": 1746883000000,
      "lastShownAt": 1746883100000,
      "timesShown": 5
    }
  ]
}
```

## Tarefas

- [ ] Criar `BackupData` — data class wrapper com `version: Int`, `exportedAt: Long`, `words: List<WordBackupEntry>`
- [ ] Criar `WordBackupEntry` — data class espelhando campos de `Word` com `id` (UUID como String, pode ser null)
- [ ] Criar `BackupSerializer` — objeto com lógica de serialização/deserialização:
  - `serialize(words: List<Word>): String` — gera JSON indentado (2 spaces)
  - `deserialize(json: String): BackupData` — parsing, rejeita com exceção se mal formatado
- [ ] Criar `BackupRepository`:
  - `export(): List<Word>` — retorna todas as palavras do banco via `WordRepository.getAllWords()`
  - `import(json: String): Int` — dado um JSON string:
    1. Parse com `BackupSerializer.deserialize()`
    2. Para cada `WordBackupEntry`:
       - Buscar se existe palavra com `word` normalizado (lowercase, trimmed) no banco
       - Se existe: substituir todos os campos **exceto `id`** (preserva UUID do banco)
       - Se não existe: gerar UUID novo e inserir
    3. Batch insert via `WordRepository.upsertAll()`
    4. Retornar número de palavras importadas (total processado, não distingue novo vs. substituído)

## Regras de Merge (Import)

| Situação | Comportamento |
|----------|---------------|
| word existe no banco (case-insensitive) | Substitui campos, preserva `id` do banco |
| word não existe no banco | Cria nova entrada com UUID gerado |
| JSON sem campo `id` | Gera UUID novo na inserção |
| JSON com campo `id` | Descartado, `id` do banco prevails |

## Normalização de Merge Key

`word.trim().lowercase()` — garante que " Gato ", "gato" e "GATO" são a mesma palavra.

## Validação

- Se JSON mal formatado: lançar `IllegalArgumentException` ou similar — a chamada deve fazer bubble até a UI
- O import é **aditivo**: palavras existentes no banco que não estão no JSON são preservadas

## Critério de Aceite

- `BackupSerializer.serialize()` produz JSON válido e indentado
- `BackupSerializer.deserialize()` rejeita JSON mal formatado com exceção
- `BackupRepository.import()` retorna contagem correta de palavras processadas
- Import de palavra duplicada (case-insensitive) substitui os dados mas preserva o `id` original do banco
- `./gradlew classes` succeeds

## Arquivos

Novos:
- `data/backup/BackupData.kt`
- `data/backup/BackupSerializer.kt`
- `data/backup/BackupRepository.kt`

Modificados:
- `data/repository/WordRepository.kt` — adiciona `upsertAll()` se ainda não feito na Issue 1