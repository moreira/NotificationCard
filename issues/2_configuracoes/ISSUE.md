# Issue #2 — Configurações

## Objetivo
Implementar persistência de configurações via SharedPreferences e tela de configurações.

## Dados

### Settings (SharedPreferences)
```
intervalMinutes: Int (default: 60, mínimo: 1)
timerEnabled: Boolean (default: true)
```

### Repository
- `SettingsRepository` com getters/setters reativos via Flow
- Métodos: `getInterval()`, `setInterval(minutes: Int)`, `getTimerEnabled()`, `setTimerEnabled(enabled: Boolean)`

## Tela

### Configurações (`SettingsScreen`)

```
+----------------------------------+
|  ← Configurações                  |
+----------------------------------+
|                                  |
|  Intervalo entre notificações    |
|                                  |
|  [60] minutos                    |
|  [+ ] [-]                        |
|                                  |
|  --- linha separadora ---        |
|                                  |
|  Timer de notificações           |
|  [===ON===]                       |
|                                  |
+----------------------------------+
```

- Campo numérico com botões +/- para intervalo
- Toggle switch para timer on/off
- Validação: intervalo mínimo 1 minuto

## Critério de aceite
- [ ] Configurações persistem entre sessões
- [ ] Mudanças aplicam immediately
- [ ] Intervalo mínimo de 1 minuto
- [ ] UI responsiva com estado do toggle
