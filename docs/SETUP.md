# Setup rápido — Kotlin Multiplatform (KMP) hybrid

Pré-requisitos mínimos:

- Node.js 18+
- Kotlin 1.9+
- Android Studio (SDK)
- Java 17 ou 21

Passos básicos:

1. No diretório `meu-app` / `ionic-app`, instale dependências Node e sincronize Capacitor.

```bash
cd meu-app
npm install
npm run cap:sync:android:kmp
```

2. Para build Android do módulo KMP, abra o projeto Android no Android Studio ou use Gradle:

```bash
cd meu-app/kmp_module
./gradlew assembleDebug
```

Notas:
- Ajuste `meu-app/kmp_module/build.gradle.kts` conforme sua versão do Kotlin/Compose.

iOS (KMP) — passos iniciais:

1. Habilite targets iOS no `meu-app/kmp_module/build.gradle.kts` (ex.: `iosArm64()`, `iosSimulatorArm64()`).
2. No `meu-app/ios/App`, adicione o plugin Swift (`Plugins/KMPRouter.swift`) — um scaffold básico foi adicionado.
3. Gere e sincronize o projeto iOS com `npm run cap:add:ios:kmp` na primeira vez e depois `npm run cap:sync:ios:kmp`.

```bash
cd meu-app
npm run cap:add:ios:kmp
npm run cap:sync:ios:kmp
```

Observação: o hosting do Compose Multiplatform em iOS pode requerer abordagens específicas (SwiftUI/UIViewController). Esta implementação fornece um scaffold iOS que apresenta uma tela placeholder e devolve dados ao Ionic via Capacitor.
