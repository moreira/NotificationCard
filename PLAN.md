# Plano — Backup/Import de Vocabulário

## Objetivo

Feature de backup e restore do vocabulário do aplicativo via arquivo JSON, permitindo export (backup) e import (restore) manual pelo usuário.

---

## Decisões de Design

| # | Decisão | Choice | Rationale |
|---|---------|--------|-----------|
| 1 | Formato | JSON human-readable (indentado, 2 spaces) | Backup deve ser inspectável/editável pelo usuário; vocabulários típicos < 10KB |
| 2 | Merge key | `word` normalizado com `lowercase()` | Identifica palavras de forma único para o merge; `lowercase()` preserva CJK intacto |
| 3 | Case comparison | Case-insensitive ("Gato" = "gato") | Suporta japonês, chinês e outras línguas sem side effects |
| 4 | Estratégia de merge | Upsert: replace completo da palavra existente / adiciona nova | "Importar" significa trazer o estado exato que foi exportado |
| 5 | UUID | Preserva UUID do banco ao substituir; aceita UUID novo ou sem ID no JSON | Evita quebrar referências em notificações pendentes; compatible com exports antigos |
| 6 | UI | Dois botões em Configurações: "Exportar" e "Importar" | Mantém todas as settings em uma tela; simplicidade |
| 7 | File picker | SAF (Storage Access Framework) | Funciona em todos Android, sem permissões especiais, usuário escolhe destino |
| 8 | Erro de parsing | Rejeita arquivo inteiro se mal formatado | Não deixa usuário em estado inconsistente silenciosamente |
| 9 | Serialização | Kotlinx.serialization | choice moderna do ecossistema Kotlin, compile-time safety |
| 10 | Scope | Só vocabulário (Word entities); SharedPreferences não incluídas | Settings são preferências pessoais, não dados de backup |
| 11 | Comportamento da importação | Aditiva (palavras existentes não presente no JSON são preservadas) | Preserva palavras adicionadas após o último backup |

---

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

- `version`: inteiro para suporte a migrations futuras do formato
- `exportedAt`: timestamp Unix (ms) da geração do backup
- `words`: array com todas as palavras

---

## Estrutura de Implementação

### Novos arquivos

| Arquivo | Responsabilidade |
|---------|------------------|
| `BackupRepository` | Lógica de export/import: normalização de key, merge, parsing JSON |
| `BackupSerializer` | Serialização/deserialização com Kotlinx.serialization |
| `BackupConfigScreen.kt` | UI: dois botões "Exportar" / "Importar" em Configurações |

### Modificações

| Arquivo | Mudança |
|---------|---------|
| `WordRepository` | Pode precisar de `getAllSuspend()` (já existe `getAllWords()`) e método de upsert bulk |
| `WordDao` | Adicionar `insertAll()` com `OnConflictStrategy.REPLACE` para bulk upsert |
| `WordEntity` | Adicionar `@Serializable` (se ainda não tiver) |
| `ConfigScreen` | Injetar botões de Exportar/Importar |

### Fluxos

**Export:**
1. Usuário toca "Exportar" → SAF abre dialog de salvar
2. App gera JSON → Write to Uri escolhida pelo usuário
3. Toast de sucesso/erro

**Import:**
1. Usuário toca "Importar" → SAF abre dialog de abrir
2. App lê JSON → valida formato
3. Se válido: upsert palavra a palavra, ignorando duplicates de UUID
4. Toast com resultado ("X palavras importadas")
5. Se inválido: rejeita, mostra erro

---

## Detalhes Técnicos

- **Dependência a adicionar**: `kotlinx.serialization` plugin + runtime
- **Persistência de UID no merge**: ao substituir, `id` do banco é preservado regardless do UUID no JSON
- **Normalização de merge key**: `word.trim().lowercase()` — trim evita " gato " vs "gato"
- **Storage Access Framework**: usar `Intent.ACTION_CREATE_DOCUMENT` para export, `Intent.ACTION_OPEN_DOCUMENT` para import
- **Mime type**: `application/json`
- **Extensão sugerida**: `.json`
- **Nome sugerido do arquivo**: `flashcard_backup_YYYYMMDD.json`