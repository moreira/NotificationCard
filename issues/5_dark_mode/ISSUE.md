# Issue #5 — Dark Mode

## Objetivo
Implementar suporte a dark mode seguindo o sistema operacional, sem toggle manual.

## Comportamento

- O tema do app segue automaticamente o tema do sistema (light/dark)
- Não há toggle manual para dark mode nas configurações
- A detecção de tema é feita via `ComposeTheme` usando `MaterialTheme` e `dynamicDarkColorScheme` / `dynamicLightColorScheme`

## Implementação

### Cores
- Usar `DynamicColor` do Material 3 (Android 12+)
- Fallback: paleta Material 3 (light: Tertiary/Primary; dark: cores escuras pré-definidas)

### Tema
```kotlin
@Composable
fun FlashCardTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> darkColorScheme
        else -> lightColorScheme
    }
    // ... typography, etc.
}
```

## Critério de aceite
- [ ] Dark mode segue sistema operacional automaticamente
- [ ] Sem toggle manual nas configurações
- [ ] Cores adaptadas (light: fundo claro; dark: fundo escuro)
- [ ] Comportamento consistente em todas as telas
