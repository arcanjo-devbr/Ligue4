# Como executar o Órbita 4 no Android

Guia para editar o código Java no IntelliJ IDEA e executar o jogo em um celular por USB. O ambiente de referência é o Fedora 38 com Bash, JDK 21 e um Samsung Galaxy A05s com Android 15.

Execute os comandos na **raiz do projeto**, onde ficam `gradlew`, `settings.gradle` e a pasta `app/`. No IntelliJ, abra **View → Tool Windows → Terminal**.

Se acabou de clonar o repositório, comece pela [primeira execução](#primeira-execução). Se algum comando falhar, consulte o [diagnóstico por mensagem de erro](#diagnóstico-dos-erros-encontrados-no-fedora).

## Uso diário

Com o ambiente configurado, conecte o celular desbloqueado. Deixe apenas o aparelho de teste conectado e feche os emuladores.

```bash
adb devices -l
```

Quando o aparelho aparecer com o estado `device`, salve as alterações no IntelliJ e execute o comando da sua configuração.

**Configuração original do projeto**

```bash
./gradlew :app:installDebug && adb -d shell am start -n br.dev.orbita4/.MainActivity
```

**Se você adicionou o sufixo `.dev` para manter duas instalações**

```bash
./gradlew :app:installDebug && adb -d shell am start -n br.dev.orbita4.dev/br.dev.orbita4.MainActivity
```

O Gradle compila, assina e instala o APK de depuração. O `&&` só abre o jogo se a instalação terminar com sucesso. Repita o comando após editar o código. Para conferir qual variante o projeto usa, procure `applicationIdSuffix` em `app/build.gradle`.

**Verificação rápida.** Em uma partida nova, toque na coluna central. A ficha vermelha deve cair até a base e a CPU deve responder com uma ficha azul. Após as duas jogadas, restam 40 casas livres.

## Primeira execução

### 1. Abrir o projeto no IntelliJ

Em **File → Open**, selecione a pasta que contém `settings.gradle`. Importe o projeto como Gradle e use o Wrapper incluído no repositório. A primeira compilação precisa de internet para baixar o Gradle e as dependências.

| Componente | Configuração do projeto |
| --- | --- |
| JDK que executa o Gradle | 17 ou 21 |
| Código Java do app | Compatibilidade com Java 8 |
| Gradle Wrapper / Android Gradle Plugin | 8.9 / 8.7.3 |
| Android SDK | Plataforma 35, Build Tools 35.0.0 e Platform Tools |
| Celular | Android 7.0 ou superior, API mínima 24 |

Confira o Java do terminal e a JVM usada pelo Gradle.

```bash
java -version
./gradlew --version
```

Se aparecer `Permission denied`, execute `chmod +x gradlew` e repita o comando. Em **Settings → Build, Execution, Deployment → Build Tools → Gradle**, configure **Gradle JVM** com o mesmo JDK do terminal.

### 2. Localizar o Android SDK

O caminho usado no Fedora foi `$HOME/Android/Sdk`. Ajuste a primeira linha se o SDK estiver em outra pasta. Para manter a configuração entre sessões, adicione estas linhas uma vez ao fim de `~/.bashrc` e abra um novo terminal Bash. Para usar no terminal atual, execute as mesmas linhas nele.

```bash
export ANDROID_HOME="$HOME/Android/Sdk"
export PATH="$ANDROID_HOME/platform-tools:$PATH"
```

Confira os três componentes que o projeto usa.

```bash
ls "$ANDROID_HOME/platforms/android-35/android.jar"
ls "$ANDROID_HOME/build-tools/35.0.0/aapt2"
adb version
```

Se os três comandos funcionarem, pule a instalação. Se faltar algum componente, use a [Android CLI oficial](https://developer.android.com/tools/agents/android-cli) e aceite as licenças aplicáveis quando solicitado.

```bash
android --sdk="$ANDROID_HOME" sdk install platforms/android-35 build-tools/35.0.0 platform-tools
```

Para indicar o SDK ao Gradle, crie `local.properties` na raiz se ele ainda não existir.

```bash
if [ ! -f local.properties ]; then
    printf 'sdk.dir=%s\n' "$ANDROID_HOME" > local.properties
fi
grep '^sdk\.dir=' local.properties
```

Se o arquivo já existir, adicione ou corrija apenas a linha `sdk.dir` no editor. Use o caminho absoluto que aparece em `echo "$ANDROID_HOME"`. O arquivo é específico de cada computador e já consta no `.gitignore`. Mantenha também as chaves de assinatura fora do Git.

### 3. Compilar e testar sem o celular

```bash
./gradlew :app:assembleDebug :app:testDebugUnitTest
```

O resultado esperado é `BUILD SUCCESSFUL`. A versão de referência contém 18 testes unitários. O Gradle gera o APK em `app/build/outputs/apk/debug/app-debug.apk` e o relatório em `app/build/reports/tests/testDebugUnitTest/index.html`.

Se o IntelliJ ainda marcar os imports `android.*` em vermelho, confira os plugins **Android** e **Android Design Tools** em **Settings → Plugins**. Depois, abra **View → Tool Windows → Gradle** e use **Sync All Gradle Projects** ou **Reload All Gradle Projects**, conforme a versão. As classes `android.*` vêm da plataforma selecionada por `compileSdk`.

### 4. Autorizar o Galaxy A05s

1. Abra **Configurações → Sobre o telefone → Informações do software**.
2. Toque repetidamente em **Número de compilação** até o sistema confirmar a ativação do modo de desenvolvedor. Confirme o PIN se solicitado.
3. Volte a **Configurações → Opções do desenvolvedor** e ative **Depuração USB**.
4. Conecte um cabo USB que transmita dados, desbloqueie a tela e execute `adb devices -l`.
5. No celular, permita a depuração se reconhecer o computador. Repita `adb devices -l`.

| Resultado | Próxima ação |
| --- | --- |
| Só aparece `List of devices attached` | Verifique a conexão e o servidor ADB na seção abaixo. |
| `unauthorized` | O ADB encontrou o telefone. Desbloqueie a tela e aceite a solicitação de depuração. Se ela sumiu, reconecte o cabo. |
| `device` | O celular está autorizado. Volte ao [uso diário](#uso-diário). |

## Diagnóstico dos erros encontrados no Fedora

O diagnóstico seguiu três etapas. Primeiro, o Gradle precisou localizar a plataforma 35 para compilar. Depois, o ADB precisou detectar o Samsung e receber autorização. Por fim, o Android recusou atualizar o jogo instalado porque as assinaturas eram diferentes. Se o erro já ocorre em `:app:installDebug` e menciona assinaturas, vá direto à [solução do conflito](#install_failed_update_incompatible).

### `Could not find compile target android-35`

O projeto usa `compileSdk 35`. O arquivo `platforms/android-35/android.jar` precisa existir no SDK apontado por `sdk.dir`. Confira a [configuração do SDK](#2-localizar-o-android-sdk) e sincronize o Gradle. A versão do Android no telefone independe da plataforma usada para compilar.

### `bash: adb: comando não encontrado`

Teste o executável pelo caminho completo.

```bash
"$HOME/Android/Sdk/platform-tools/adb" devices -l
```

Se funcionar, o terminal ainda precisa da configuração de `PATH` da etapa 2. Se o arquivo não existir, confira a pasta do SDK e a instalação de `platform-tools`.

### O Linux reconhece o Samsung, mas o ADB não lista aparelhos

Execute `lsusb` e procure uma entrada da Samsung. Se ela não aparecer, teste outra porta e um cabo de dados. Para observar a reconexão por até 20 segundos, execute `sudo timeout 20s dmesg --follow-new` e reconecte o cabo durante esse intervalo.

Na configuração de referência, o Linux detectou o Samsung, mas a lista do ADB ficou vazia. A sequência abaixo reiniciou o servidor com o modo USB legado e o telefone passou a aparecer como `unauthorized`.

```bash
adb kill-server
ADB_USB_LEGACY=1 adb start-server
sleep 2
adb devices -l
```

Use esse recurso apenas se a detecção normal falhar. A opção vale para essa inicialização do servidor. Autorize o computador no telefone até o estado mudar para `device`.

### `INSTALL_FAILED_UPDATE_INCOMPATIBLE`

O Gradle chegou à instalação. O telefone já tinha um aplicativo com o identificador `br.dev.orbita4` assinado com outra chave. Isso pode acontecer ao instalar o APK pronto e depois compilar o código em outro computador. Escolha uma das alternativas.

**Manter o jogo e o placar originais.** Em `app/build.gradle`, dentro de `android { ... }`, adicione o bloco abaixo no mesmo nível de `defaultConfig` e `compileOptions`. Se já existir `buildTypes`, inclua apenas a configuração de `debug` nele.

```groovy
buildTypes {
    debug {
        applicationIdSuffix ".dev"
    }
}
```

Sincronize o Gradle e use o segundo comando de [uso diário](#uso-diário). O Android instala `br.dev.orbita4.dev` com um placar próprio. A classe Java continua sendo `br.dev.orbita4.MainActivity`, por isso o comando de abertura usa o nome completo depois da barra.

**Manter só a instalação local.** Desinstalar o jogo anterior **apaga a partida e o placar salvos**. Se puder perder esses dados, remova o jogo pelo celular, mantenha o identificador original e use o primeiro comando de [uso diário](#uso-diário). Atualizações posteriores com a mesma chave e o mesmo identificador preservam os dados.

Para conferir quais versões estão no celular, execute `adb -d shell pm list packages br.dev.orbita4`.

## Referências

- [Android Developers · Instalação de pacotes do SDK](https://developer.android.com/tools/agents/android-cli/commands/sdk_install)
- [Android Developers · Execução em aparelho físico](https://developer.android.com/studio/run/device) e [comandos do ADB](https://developer.android.com/tools/adb)
- [Android Developers · Notas das Platform Tools](https://developer.android.com/tools/releases/platform-tools)
- [Android Developers · Assinatura dos aplicativos](https://developer.android.com/studio/publish/app-signing) e [variantes de compilação](https://developer.android.com/build/build-variants)
- [JetBrains · Suporte ao Android no IntelliJ IDEA](https://www.jetbrains.com/help/idea/create-your-first-android-application.html)
