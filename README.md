# Ionic + Kotlin Multiplatform Hybrid (monorepo)

Exemplo monorepo mostrando integração Add-to-App entre um app Ionic (Capacitor) e um módulo Kotlin Multiplatform (KMP) com Jetpack Compose no Android.

Estrutura do repositório (espelhando o layout do projeto Flutter original, mas trocando Flutter por KMP):

```
docs/                   # Documentação e guias (ex.: SETUP.md)
ionic-app/              # App Ionic principal (plugins, src, etc.)
meu-app/                # Exemplo legado (opcional)
meu-app/kmp_module/     # Módulo Kotlin Multiplatform (commonMain + androidMain + iosMain)
android/                # Projeto Android que integra o módulo e o Capacitor
ios/                    # (futuro) integração iOS / KMP iosMain
```

---

## Estado atual

- App principal: `meu-app`
- Módulo KMP integrado: `meu-app/kmp_module`
- Fluxo implementado: Ionic → KMP → Ionic (Android; iOS via KMP future target)
- Plugin custom: `KMPRouter` (TypeScript + Kotlin)
- iOS usa `packageClassList` em `ios/App/App/capacitor.config.json`; o sync adiciona `KMPRouterPlugin` automaticamente via `scripts/sync-ios-kmp-plugin.mjs`.

---

## Estrutura relevante

```
meu-app/
├── src/plugins/kmp-router/          # Bridge TypeScript do Capacitor
│   ├── kmp-router.plugin.ts         # Interface TypeScript pública
│   └── definitions.ts               # Tipos e interfaces
├── src/app/home/                    # Botão para abrir tela KMP
├── meu-app/kmp_module/               # Módulo Kotlin Multiplatform
│   ├── commonMain/                  # Lógica compartilhada (ViewModel, casos de uso)
│   ├── androidMain/                 # Implementação Android (Compose)
│   └── iosMain/                     # Implementação iOS (futuro)
└── android/app/src/main/java/
    └── com/example/hybrid/
        ├── KMPRouterPlugin.kt        # Plugin Capacitor Android
        └── KMPRouterActivity.kt     # Activity que hospeda o Compose
```

---

## Fluxo de navegação

```
1. Ionic chama KMPRouter.navigateTo({ route, params })
2. Plugin TypeScript delega ao plugin Kotlin (Capacitor bridge)
3. KMPRouterPlugin.kt dispara KMPRouterActivity via startActivityForResult
4. Activity hospeda o Composable do kmp_module
5. KMP chama o callback/EventBus: goBack(data)
6. Activity finaliza e devolve o resultado via onActivityResult
7. Plugin resolve a Promise no Ionic com data
```

### iOS: registro automático do plugin

No app `meu-app`, o plugin iOS não precisa ser adicionado manualmente a cada sync. O fluxo `npm run cap:sync:ios:kmp` executa o build e depois roda `scripts/sync-ios-kmp-plugin.mjs`, que mantém `KMPRouterPlugin` em `ios/App/App/capacitor.config.json` dentro de `packageClassList`.

Se você precisar rodar só a parte de sincronização, use:

```bash
cd meu-app
npm run cap:sync:ios:kmp
```

---

## Plugin TypeScript (`kmp-router.plugin.ts`)

```typescript
import { registerPlugin } from '@capacitor/core';
import type { KMPRouterPlugin } from './definitions';

const KMPRouter = registerPlugin<KMPRouterPlugin>('KMPRouter', {
  web: () => import('./web').then((m) => new m.KMPRouterWeb()),
});

export { KMPRouter };
```

### `definitions.ts`

```typescript
export interface KMPRouterPlugin {
  navigateTo(options: {
    route: string;
    params?: Record<string, unknown>;
  }): Promise<{ completed: boolean; data?: Record<string, unknown> }>;
}
```

---

## Uso no Ionic

```typescript
import { KMPRouter } from '../plugins/kmp-router/kmp-router.plugin';

const result = await KMPRouter.navigateTo({
  route: '/kmp-home',
  params: { source: 'ionic' },
});

console.log(result.completed); // true
console.log(result.data);      // { message: 'Hello from KMP', ... }
```

---

## Plugin Android (`KMPRouterPlugin.kt`)

```kotlin
@CapacitorPlugin(name = "KMPRouter")
class KMPRouterPlugin : Plugin() {

    private var pendingCall: PluginCall? = null

    @PluginMethod
    fun navigateTo(call: PluginCall) {
        pendingCall = call
        val route  = call.getString("route") ?: "/"
        val params = call.getObject("params")?.toString() ?: "{}"

        val intent = Intent(context, KMPRouterActivity::class.java).apply {
            putExtra("route", route)
            putExtra("params", params)
        }
        startActivityForResult(call, intent, REQUEST_CODE)
    }

    override fun handleOnActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.handleOnActivityResult(requestCode, resultCode, data)
        if (requestCode != REQUEST_CODE) return

        val call = pendingCall ?: return
        pendingCall = null

        if (resultCode == Activity.RESULT_OK) {
            val json = data?.getStringExtra("result") ?: "{}"
            val result = JSObject(json)
            call.resolve(JSObject().apply {
                put("completed", true)
                put("data", result)
            })
        } else {
            call.resolve(JSObject().apply {
                put("completed", false)
            })
        }
    }

    companion object {
        private const val REQUEST_CODE = 1001
    }
}
```

---

## Activity Android (`KMPRouterActivity.kt`)

```kotlin
class KMPRouterActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val route  = intent.getStringExtra("route")  ?: "/"
        val params = intent.getStringExtra("params") ?: "{}"

        setContent {
            KMPApp(
                route  = route,
                params = params,
                onGoBack = { resultData ->
                    val intent = Intent().apply {
                        putExtra("result", resultData.toString())
                    }
                    setResult(Activity.RESULT_OK, intent)
                    finish()
                }
            )
        }
    }
}
```

---

## Módulo KMP (`meu-app/kmp_module/commonMain`)

### `KMPApp.kt` (androidMain)

```kotlin
@Composable
fun KMPApp(
    route: String,
    params: String,
    onGoBack: (JSONObject) -> Unit
) {
    when (route) {
        "/kmp-home" -> KMPHomeScreen(onGoBack = onGoBack)
        else        -> Text("Rota não encontrada: $route")
    }
}
```

### `KMPHomeScreen.kt`

```kotlin
@Composable
fun KMPHomeScreen(onGoBack: (JSONObject) -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Tela KMP 🚀", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(24.dp))

        Button(onClick = {
            val data = JSONObject().apply {
                put("message", "Hello from KMP")
                put("timestamp", System.currentTimeMillis())
            }
            onGoBack(data)
        }) {
            Text("Voltar para Ionic")
        }
    }
}
```

---

## Registro do plugin no `AndroidManifest.xml`

```xml
<activity
    android:name=".KMPRouterActivity"
    android:theme="@style/AppTheme"
    android:configChanges="orientation|keyboardHidden|keyboard|screenSize|locale"
    android:exported="false" />
```

## Registro no `MainActivity.kt`

```kotlin
class MainActivity : BridgeActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        registerPlugin(KMPRouterPlugin::class.java)
        super.onCreate(savedInstanceState)
    }
}
```

---

## `meu-app/kmp_module/build.gradle.kts` (resumo)

```kotlin
kotlin {
    androidTarget {
        compilations.all {
            kotlinOptions { jvmTarget = "17" }
        }
    }
    // iosArm64()   // habilitar na fase iOS
    // iosSimulatorArm64()

    sourceSets {
        commonMain.dependencies {
            implementation(libs.kotlinx.coroutines.core)
        }
        androidMain.dependencies {
            implementation(libs.androidx.activity.compose)
            implementation(libs.androidx.compose.ui)
            implementation(libs.androidx.compose.material3)
        }
    }
}
```

---

## Scripts (`meu-app/package.json`)

```json
{
  "scripts": {
    "cap:sync:android:kmp": "npm run build && npx cap sync android && cd android && ./gradlew assembleDebug",
    "cap:sync:ios:kmp":     "npm run build && npx cap sync ios",
    "cap:sync:all:kmp":     "npm run cap:sync:android:kmp && npm run cap:sync:ios:kmp"
  }
}
```

---

## Pré-requisitos

| Ferramenta             | Versão mínima |
|------------------------|---------------|
| Node.js                | 18+           |
| Kotlin                 | 1.9+          |
| Kotlin Multiplatform   | 0.7+ (plugin) |
| Android Studio         | Hedgehog+     |
| Android SDK            | API 24+       |
| Xcode *(futuro iOS)*   | 15+           |
| CocoaPods *(futuro)*   | 1.14+         |
| Java                   | 17 ou 21      |

---

## Build rápido

```bash
cd meu-app

# Android
npm run cap:sync:android:kmp

# Instalar diretamente no emulador/device
cd android
./gradlew installDebug

# iOS (futuro)
npm run cap:sync:ios:kmp
cd ios/App
xcodebuild \
  -workspace App.xcworkspace \
  -scheme App \
  -configuration Debug \
  -sdk iphonesimulator \
  -destination 'platform=iOS Simulator,name=iPhone 16' \
  build
```

---

## Roadmap de fases

### Fase 1 — MVP Android ✅
- [x] Plugin KMPRouter TypeScript + Kotlin
- [x] KMPRouterActivity hospedando Compose
- [x] Fluxo bidirecional Ionic ↔ KMP
- [x] Passagem de parâmetros (`route`, `params`)
- [x] Retorno de dados estruturados (`data`)

### Fase 2 — Shared Logic KMP
- [ ] ViewModel compartilhado em `commonMain`
- [ ] Repository pattern com `kotlinx-coroutines`
- [ ] Injeção de dependência (Koin Multiplatform)

### Fase 3 — iOS
- [ ] Habilitar targets `iosArm64` e `iosSimulatorArm64`
- [ ] Capacitor plugin Swift equivalente
- [ ] SwiftUI ou Compose iOS hosting

### Fase 4 — Deep Link & Roteamento
- [ ] Tabela de rotas centralizada no KMP
- [ ] Passagem de objetos complexos (serialização KotlinX)
- [ ] Animações de transição nativas

---

## Diferenças em relação à versão Flutter (https://github.com/vagnersabadi/ionic-flutter-hybrid)

| Aspecto               | Flutter (anterior)               | Kotlin Multiplatform (atual)          |
|-----------------------|----------------------------------|---------------------------------------|
| Módulo nativo         | Flutter Add-to-App               | KMP + Compose Multiplatform           |
| Comunicação           | MethodChannel                    | ActivityResult + Callback             |
| UI nativa             | Flutter Engine                   | Jetpack Compose                       |
| Compartilhamento iOS  | FlutterViewController            | KMP iosMain (futuro)                  |
| Build toolchain       | `flutter build aar`              | Gradle KMP plugin                     |
| Tamanho do binário    | +10 MB (engine)                  | ~2–4 MB (sem engine extra)            |

---

## Troubleshooting

**`Plugin not found: KMPRouter`**
→ Verifique se `registerPlugin(KMPRouterPlugin::class.java)` está em `MainActivity.kt` antes de `super.onCreate`.

**`ClassNotFoundException: KMPRouterActivity`**
→ Confirme o registro no `AndroidManifest.xml` com o package correto.

**Compose não renderiza**
→ Verifique se a Activity usa `setContent {}` e que o tema de Material3 está aplicado.

**`./gradlew assembleDebug` falha com Java version mismatch**
→ Defina `JAVA_HOME` apontando para JDK 17 ou 21. KMP não suporta Java 22 em alguns plugins Gradle.