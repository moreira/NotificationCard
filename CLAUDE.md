# Flash Card Notification App — Plano

## Stack
- **Platform**: Android 8+ (API 26+)
- **UI**: Jetpack Compose
- **Persistence**: Room (Words) + SharedPreferences (settings)
- **Scheduling**: WorkManager

## Validação

A validação de qualquer funcionalidade deve rodar os testes e o comando de build o aplicativo usando o comando:

Testes:

```
$ ./gradlew tests
```

Build:
```
$ ./gradlew classes
```

## Entidades

### Word
| Campo | Tipo | Descrição |
|-------|------|-----------|
| id | UUID | primary key |
| word | String | palavra (required) |
| translation | String | tradução (required) |
| examples | String | texto livre com newlines |
| weight | Int | 1-100, default 20 |
| createdAt | Long | timestamp |
| lastShownAt | Long? | timestamp |
| timesShown | Int | contador |

### Settings (SharedPreferences)
| Campo | Tipo | Descrição |
|-------|------|-----------|
| intervalMinutes | Int | intervalo entre notificações |
| timerEnabled | Boolean | toggle do timer |

## Fluxo de Notificação
1. Timer firing → notificação **colapsada** (só a palavra)
2. Usuário expande → vê tradução + exemplos + 3 ações:
   - **Mostrar mais**: weight +1, dismiss
   - **Mostrar menos**: weight -1, dismiss
   - **Ok**: weight inalterado, dismiss
   - **Clique na notificação**: abre app no flash card
3. Timer só recomeça após ação do usuário
4. Se não houver palavras, timer não dispara

## App Screens

### Main Screen
- Flash card aleatório
- Botão "Editar Vocabulário"
- Botão "Configurações"

### Lista de Palavras
- Lista de todas as palavras (word + weight)
- FAB para adicionar nova
- Swipe to delete

### Editar Palavra
- Campo: word (required)
- Campo: translation (required)
- Textarea: examples (livre, newlines preservados)

### Configurações
- Intervalo entre notificações (minutos)
- Toggle: timer on/off

## Comportamentos
- **Dark mode**: segue o sistema (sem toggle)
- **Notificações sobrevivem reboot**: WorkManager reage a BOOT_COMPLETED
- **Abrir da notificação**: flash card da palavra específica
- **Abrir normal**: flash card aleatório
- **Peso**: 1-100, +1/-1 por clique, sem teto/piso

## Notificação
- **Canal**: um só ("Flash Cards"), API 26+
- **Colapsada**: título = palavra
- **Expandida**: tradução + exemplos (textos com newlines)
