# Guideline Overlay (Android)

Aplicativo Android genérico que exibe linhas-guia (mira) sobrepostas à tela usando `WindowManager`, `Canvas` e um `Foreground Service`. Não integra com outros apps, não lê memória e utiliza apenas Kotlin e AndroidX.

## Requisitos
- Android Studio Hedgehog (2023.1.1) ou superior
- JDK 17
- Gradle 8+ / Kotlin 1.9+
- Dispositivo ou emulador com Android 8.0 (API 26) até Android 14 (API 34)

## Como compilar no Android Studio
1. Extraia o arquivo `guideline-overlay.zip`.
2. Abra o Android Studio → **File → Open** e selecione a pasta `guideline-overlay`.
3. Aguarde a sincronização automática do Gradle.
4. Conecte um dispositivo ou inicie um emulador e clique em **Run**.

## Como ativar a permissão de sobreposição
1. Ao abrir o aplicativo, toque em **Conceder permissão de sobreposição**.
2. Nas configurações do Android que serão abertas, localize **Guideline Overlay** e ative a chave **Permitir sobreposição a outros apps**.
3. Volte ao aplicativo e toque em **Iniciar Overlay**.
4. (Android 13+) Aceite a permissão de notificação para exibir o aviso persistente do serviço em segundo plano.

## Como usar
- **Arrastar marcadores:** toque e arraste o círculo ciano (origem) ou o círculo branco (direção) para posicionar a linha.
- **Trocar modo:** toque no botão flutuante no canto superior direito para alternar entre **Modo: Reta** e **Modo: Reflexão**.
- **Mostrar / Ocultar:** agite o aparelho (shake) para alternar a visibilidade das linhas.

## Como ajustar dimensões (`res/values/dimens.xml`)
Você pode personalizar o visual e a área de toque editando `app/src/main/res/values/dimens.xml`:
- `guideline_stroke_width`: espessura das linhas.
- `origin_marker_radius` e `target_marker_radius`: tamanho dos marcadores visuais.
- `touch_drag_radius`: raio da área sensível ao toque para arrastar os pontos.
- `dash_length` e `dash_gap`: padrão tracejado da linha refletida.
- `toggle_button_margin`, `toggle_button_padding_h`, `toggle_button_padding_v`, `toggle_button_text_size`: tamanho e espaçamento do botão flutuante.
