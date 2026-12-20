# FPS Counter (Android)

App Android simples que mostra a taxa de quadros (FPS) da própria tela/app em tempo real usando `Choreographer`.

## Como gerar o APK (GitHub Actions)

1. Crie um repositório no GitHub e envie estes arquivos.
2. Abra a aba **Actions** do repositório.
3. Rode o workflow **Build APK** (ou faça um push na branch `main`).
4. Baixe o artefato `fps-counter-debug-apk` e instale o APK no celular.

## Build local (PC)

Requer Android Studio / Android SDK + JDK 17.

```bash
./gradlew assembleDebug
```

O APK fica em `app/build/outputs/apk/debug/app-debug.apk`.
