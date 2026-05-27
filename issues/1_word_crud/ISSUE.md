# Issue #1 — Entidade Word e CRUD Completo

## Objetivo
Implementar a entidade `Word` com persistence Room, incluindo CRUD completo (Create, Read, Update, Delete).

## Dados

### Modelo Word (Room Entity)
```
id: UUID (primary key, auto-generate)
word: String (required, not blank)
translation: String (required, not blank)
examples: String (optional, livre com newlines preservados)
weight: Int (1-100, default 20)
createdAt: Long (timestamp da criação)
lastShownAt: Long? (nullable, timestamp da última exibição)
timesShown: Int (contador de exibições)
```

### DAO
- `getAll(): Flow<List<Word>>`
- `getById(id: UUID): Flow<Word?>`
- `insert(word: Word)`
- `update(word: Word)`
- `delete(word: Word)`
- `deleteAll()`
- `getRandom(): Flow<Word?>` — palavra aleatória (usada no main screen)

### Repository
- `WordRepository` implementando padrão com Flow
- Métodos espelhando o DAO

### ViewModel
- `WordListViewModel`: lista de palavras, delete
- `WordEditViewModel`: adicionar/editar palavra, validação

## Telas

### Lista de Palavras (`WordListScreen`)

```
+----------------------------------+
|  ← Vocabulário                   |
+----------------------------------+
|  [Search bar - opcional]         |
+----------------------------------+
|  apple          ⚖ weight: 20     |
|  translations...                 |
|  --- delete on swipe ---          |
|                                  |
|  banana         ⚖ weight: 15     |
|  translations...                 |
|  --- delete on swipe ---          |
|                                  |
|  cat            ⚖ weight: 25     |
|  translations...                 |
|  --- delete on swipe ---          |
|                                  |
|                           [+]    |
+----------------------------------+
```

- Cada item mostra: palavra + translation preview + weight badge
- Swipe para deletar (com confirmação)
- FAB (+) para adicionar nova palavra
- Click no item abre edição

### Editar Palavra (`WordEditScreen`)

```
+----------------------------------+
|  ← [Adicionar/Editar Palavra]    |
+----------------------------------+
|                                  |
|  Palavra *                       |
|  +----------------------------+  |
|  | apple                      |  |
|  +----------------------------+  |
|                                  |
|  Tradução *                      |
|  +----------------------------+  |
|  | maçã                       |  |
|  +----------------------------+  |
|                                  |
|  Exemplos                       |
|  +----------------------------+  |
|  | The apple is red           |  |
|  | I ate an apple             |  |
|  +----------------------------+  |
|                                  |
|  Peso: [====-----------] 20      |
|                                  |
|  +----------------------------+  |
|  |        SALVAR              |  |
|  +----------------------------+  |
+----------------------------------+
```

- Campos obrigatórios: word, translation (com validação inline)
- Slider para weight (1-100)
- Botão salvar (desabilitado se inválido)
- Navegação: back salva automaticamente

## Fluxo

1. Main Screen → "Editar Vocabulário" → WordListScreen
2. WordListScreen → FAB (+) → WordEditScreen (nova)
3. WordListScreen → Item click → WordEditScreen (editar)
4. WordListScreen → Swipe → confirmação → delete

## Critério de aceite
- [ ] CRUD completo funcionando via Room
- [ ] Validação: campos obrigatórios semallow blank
- [ ] Swipe-to-delete com undo snackbar (opcional: confirmação)
- [ ] Weight ajustável via slider
- [ ] Flow reativo: lista atualiza automaticamente
