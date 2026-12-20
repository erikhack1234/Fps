# FPS Counter (Android)

App Android que mostra um contador de FPS em **overlay** (flutuando no canto da tela) enquanto você usa o celular.

## Como usar
1. Instale o APK.
2. Abra o app e toque em **Iniciar contador (overlay)**.
3. Conceda a permissão **"Exibir sobre outros apps"** (e notificação, se pedido).
4. O contador aparece no canto da tela — você pode arrastar para mover.
5. Para parar, abra o app e toque em **Parar contador** (ou use a ação na notificação).

## Como gerar o APK (GitHub Actions)
1. Faça push para o GitHub.
2. Abra a aba **Actions** do repositório.
3. Abra o run do workflow **Build APK**.
4. Baixe o artefato `fps-counter-debug-apk`.

## Observações
- O contador usa `Choreographer` para medir os frames renderizados (vsync) do processo do overlay.
- Em alguns aparelhos, pode ser necessário permitir overlay/bateria em segundo plano nas configurações.
