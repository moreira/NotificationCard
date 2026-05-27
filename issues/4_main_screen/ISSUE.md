# Issue #4 — Main Screen (Flash Card)

## Objetivo
Implementar a tela principal com flash card aleatório e navegação para outras telas.

## Tela

### Main Screen (`MainScreen`)

```
+----------------------------------+
|  Flash Card                      |
+----------------------------------+
|                                  |
|  +----------------------------+  |
|  |                            |  |
|  |                            |  |
|  |         apple              |  |
|  |                            |  |
|  |     [Toque para revelar]   |  |
|  |                            |  |
|  +----------------------------+  |
|                                  |
|  +----------------------------+  |
|  |  ✏ Editar Vocabulário      |  |
|  +----------------------------+  |
|                                  |
|  +----------------------------+  |
|  |  ⚙ Configurações           |  |
|  +----------------------------+  |
|                                  |
+----------------------------------+
```

### Estado Revelado (após toque)

```
+----------------------------------+
|  Flash Card                      |
+----------------------------------+
|                                  |
|  +----------------------------+  |
|  |                            |  |
|  |         apple              |  |
|  |                            |  |
|  |         ─────              |  |
|  |         maçã               |  |
|  |                            |  |
|  |  The apple is red          |  |
|  |  I ate an apple today      |  |
|  |                            |  |
|  +----------------------------+  |
|                                  |
|  +----------------------------+  |
|  |  ✏ Editar Vocabulário      |  |
|  +----------------------------+  |
|                                  |
|  +----------------------------+  |
|  |  ⚙ Configurações           |  |
|  +----------------------------+  |
|                                  |
+----------------------------------+
```

## Comportamento

1. **Abertura normal**: exibe flash card aleatório da base
2. **Deep link (da notificação)**: exibe flash card da palavra específica (via wordId extra)
3. **Toque no card**: revela tradução e exemplos (toggle flip)
4. **Card vazio** (sem palavras): mensagem "Adicione palavras para começar"

## Navegação

```
MainScreen
    ├── "Editar Vocabulário" → WordListScreen
    │       └── Item click → WordEditScreen (editar)
    │       └── FAB (+) → WordEditScreen (nova)
    └── "Configurações" → SettingsScreen
```

## Critério de aceite
- [ ] Flash card aleatório exibido ao abrir app
- [ ] Toque revela/esconde tradução + exemplos
- [ ] Deep link abre palavra específica
- [ ] Estado vazio tratado (sem palavras cadastradas)
- [ ] Navegação para Editar Vocabulário e Configurações funcional
