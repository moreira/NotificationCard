# Issue 3 — UI: Botões de Exportar/Importar em Configurações

## Objetivo

Adicionar interface de backup na tela de Configurações: dois botões (Exportar e Importar) que disparam os fluxos SAF e reportam resultado via Toast.

## Wireframe

```
┌─────────────────────────────┐
│  ← Configurações             │
├─────────────────────────────┤
│                             │
│  Intervalo entre            │
│  notificações                │
│  [−]  15 min  [+]            │
│                             │
│  ━━━━━━━━━━━━━━━━━━━━━━━━━  │
│                             │
│  Timer                      │
│  [  Ativado          ●──○]  │
│                             │
│  ━━━━━━━━━━━━━━━━━━━━━━━━━  │
│                             │
│  Backup                     │
│  ┌───────────────────────┐ │
│  │  📤 Exportar Backup    │ │
│  └───────────────────────┘ │
│  ┌───────────────────────┐ │
│  │  📥 Importar Backup    │ │
│  └───────────────────────┘ │
│                             │
└─────────────────────────────┘
```

## Tarefas

- [ ] Criar `BackupUiState` — data class com `isLoading: Boolean`, `message: String?` (para Toast)
- [ ] Criar `BackupViewModel` — expõe `exportBackup(context, uri)` e `importBackup(context, uri)`:
  - `exportBackup`: abre SAF com `ACTION_CREATE_DOCUMENT`, `mimeType=application/json`,文件名 = `flashcard_backup_YYYYMMDD.json`
  - `importBackup`: abre SAF com `ACTION_OPEN_DOCUMENT`, aceita `.json`
  - Chama `BackupRepository.export()` / `import()` e atualiza UiState com resultado
- [ ] Modificar `SettingsScreen`: adicionar seção "Backup" com dois `OutlinedButton`s
- [ ] Integrar `BackupViewModel` com `SettingsScreen` via `collectAsState()` para `message`
- [ ] Mostrar `Toast` quando `message` não for null (sucesso ou erro)
- [ ] Ao exportar: pegar resultado de `BackupRepository.export()`, serializar com `BackupSerializer.serialize()`, escrever no `OutputStream` da Uri
- [ ] Ao importar: ler JSON do `InputStream` da Uri, passar string para `BackupRepository.import()`

## Fluxos

### Export
1. Usuário toca "Exportar Backup"
2. SAF abre dialog "Salvar como"
3. App gera JSON → escreve no OutputStream da Uri selecionada
4. Toast: "Backup exportado com sucesso (X palavras)"

### Import
1. Usuário toca "Importar Backup"
2. SAF abre dialog "Abrir arquivo"
3. App lê JSON do InputStream → passa para BackupRepository
4. Toast: "X palavras importadas" ou "Erro: arquivo inválido"

## SAF Details

- **Export**: `Intent.ACTION_CREATE_DOCUMENT` + `EXTRA_INITIAL_URI` ( Downloads )
- **Import**: `Intent.ACTION_OPEN_DOCUMENT`
- **Mime type**: `application/json`
- **Filename export**: `flashcard_backup_YYYYMMDD.json`
- **Extensão aceita no import**: `.json`

## Critério de Aceite

- Botões "Exportar Backup" e "Importar Backup" aparecem na tela de Configurações
- Tocar "Exportar" abre o picker de salvar e produce JSON válido
- Tocar "Importar" abre o picker de arquivo e importa palavras do JSON
- Toast mostra quantidade de palavras importadas/exportadas
- Toast mostra mensagem de erro em caso de JSON mal formatado
- `./gradlew classes` succeeds

## Arquivos

Novos:
- `ui/backup/BackupUiState.kt`
- `ui/backup/BackupViewModel.kt`

Modificados:
- `ui/settings/SettingsScreen.kt`
- `ui/settings/SettingsViewModel.kt` (não deveria mudar — Backup é independente)