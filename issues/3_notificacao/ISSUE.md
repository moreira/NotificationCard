# Issue #3 — Sistema de Notificação com WorkManager

## Objetivo
Implementar o sistema completo de notificações com timer configurável, ações do usuário e sobrevivência a reboot.

## Dados

### Notificação (Expanded)
```
Título: palavra (ex: "apple")
Conteúdo: tradução (ex: "maçã")
Detalhe expandido: exemplos (com newlines preservados)
Actions: [Mostrar mais] [Mostrar menos] [Ok]
```

### Canal
- ID: `"flash_cards"`
- Nome: `"Flash Cards"`
- Importância: HIGH (shows heads-up)
- Descrição: `"Notificações de vocabulário para estudo"`

## WorkManager

### FlashCardWorker
- PeriodicWorkRequest com interval configurable
- Só executa se `timerEnabled == true`
- Só executa se houver palavras na base
- Ao executar:
  1. Seleciona palavra aleatória (baseado em weight)
  2. Atualiza `lastShownAt` e `timesShown`
  3. Cria notificação expandida
  4. **Não** reinicia o timer até ação do usuário

### Boot Receiver
- BroadcastReceiver para `BOOT_COMPLETED`
- Reagenda o worker quando o dispositivo reinicia

## Notificação — Comportamento

### Estado Colapsado
```
+------------------------+
| 📚 apple               |
| toque para ver mais    |
+------------------------+
```

### Estado Expandido
```
+------------------------+
| 📚 apple               |
+------------------------+
| maçã                   |
|                        |
| The apple is red        |
| I ate an apple today    |
+------------------------+
| [Mostrar mais] [Mostrar menos] [Ok] |
+------------------------+
```

### Ações
- **Mostrar mais**: `weight += 1`, dismiss notification, NÃO reinicia timer
- **Mostrar menos**: `weight -= 1`, dismiss notification, NÃO reinicia timer
- **Ok**: weight inalterado, dismiss notification, NÃO reinicia timer
- **Clique na notificação**: abre app no flash card específico, reinicia timer

## Fluxo

```
Timer firing (sem ação do usuário pendente)
    ↓
Verifica: timerEnabled? → não → aborta
    ↓
Verifica: existem palavras? → não → aborta
    ↓
Seleciona palavra aleatória (weight-based)
    ↓
Atualiza lastShownAt, timesShown
    ↓
Exibe notificação expandida
    ↓
[Aguarda ação do usuário]
    ↓
Processa ação (Mostrar mais/menos/Ok)
    ↓
[reinicia timer se clicou na notificação, senão aguarda próxima ação]
```

## Deep Link da Notificação
- PendingIntent com extra: `wordId: UUID`
- MainActivity interpreta o deep link e abre flash card específico

## Critério de aceite
- [ ] Notificação expandida mostra palavra, tradução e exemplos
- [ ] 3 ações funcionais que ajustam weight
- [ ] Timer não reinicia após ações (só após clique na notificação)
- [ ] Worker reagenda após reboot (BOOT_COMPLETED)
- [ ] Se não houver palavras, timer não dispara
- [ ] Canal de notificação criado na inicialização do app
