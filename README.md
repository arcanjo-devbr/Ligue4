# Órbita 4

Jogo offline para Android, escrito em Java. O humano começa com 21 fichas vermelhas e a CPU responde com 21 fichas azuis. Cada toque escolhe uma coluna. A primeira sequência de quatro ou mais fichas da mesma cor vence. O empate só ocorre se as 42 casas estiverem marcadas e ninguém tiver vencido.

**[Como executar no celular com o IntelliJ e o Fedora](documentacao/EXECUCAO.md)** · [Uso diário](documentacao/EXECUCAO.md#uso-diário) · [Primeira execução](documentacao/EXECUCAO.md#primeira-execução) · [Solução de problemas](documentacao/EXECUCAO.md#diagnóstico-dos-erros-encontrados-no-fedora)

## Jogar com o APK pronto

O arquivo `apk/Orbita4.apk` é uma compilação de depuração para Android 7.0 (API 24) ou superior. É um pacote para testes locais, assinado com uma chave de desenvolvimento. A chave privada não acompanha a entrega.

1. Abra o APK no seu aparelho Android ou arraste-o para um emulador já iniciado.
2. Toque em qualquer ponto de uma coluna disponível. O anel identifica suas fichas e o losango identifica as da CPU.
3. Aguarde a resposta azul. A borda clara indica a última ficha. No fim, os círculos verdes mostram o alinhamento vencedor.
4. Use **Jogar novamente** após a vitória ou o empate. A rodada anterior termina e o placar é mantido. O botão **?** mostra as regras.

A partida e o placar são salvos em `SharedPreferences`. Desinstalar o aplicativo ou remover os dados apaga o placar. O APK pronto e uma compilação local podem ter assinaturas diferentes. Para manter as duas versões no mesmo celular, veja [como separar a versão de desenvolvimento](documentacao/EXECUCAO.md#install_failed_update_incompatible).

## Executar pelo código-fonte

Abra a pasta que contém `settings.gradle` no IntelliJ IDEA ou Android Studio. Use JDK 17 ou 21, Android SDK 35, Build Tools 35.0.0 e Platform Tools. O projeto inclui o Gradle Wrapper 8.9, o Android Gradle Plugin 8.7.3 e JUnit 4.13.2. A primeira sincronização do Gradle baixa as dependências.

No Fedora, abra o terminal na raiz do projeto. Com a depuração USB ativa e apenas o celular de teste conectado, confira se o aparelho aparece como `device`.

```bash
adb devices -l
```

Na configuração original, execute o comando abaixo sempre que quiser instalar e abrir a versão atualizada. Se o projeto usar o sufixo `.dev`, siga o [comando da variante de desenvolvimento](documentacao/EXECUCAO.md#uso-diário).

```bash
./gradlew :app:installDebug && adb -d shell am start -n br.dev.orbita4/.MainActivity
```

### Compilar e testar pelo terminal

No Linux ou macOS, com o JDK no PATH e o Android SDK indicado por ANDROID_HOME ou local.properties, execute

```bash
./gradlew :app:assembleDebug :app:testDebugUnitTest
```

No Windows PowerShell, execute

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest
```

O Gradle produz `app/build/outputs/apk/debug/app-debug.apk` e o relatório `app/build/reports/tests/testDebugUnitTest/index.html`.

Também é possível compilar no Linux diretamente com o SDK. Defina ANDROID_HOME, instale o utilitário zip, deixe o JDK no PATH e execute `bash compilar-sdk.sh`. A saída fica em `build/sdk/Orbita4.apk`. Esse foi o processo usado para gerar o APK entregue. O script cria uma chave local de depuração. Para distribuição pública, configure uma chave própria de lançamento.

## Estrutura do código

Os fontes estão em `app/src/main/java/br/dev/orbita4/`. O pacote `dominio` não depende de classes do Android.

| Arquivo ou grupo | Responsabilidade |
| --- | --- |
| MainActivity e Painel | Conectam os botões à partida, animam a queda, exibem o placar e salvam o estado. |
| Tabuleiro, Linha, Coluna e Casa | Mantêm 42 casas únicas. As coordenadas públicas começam em 1 e a linha 6 é a base. |
| Ficha e Cor | Aplicam Flyweight com três representações imutáveis. Cada casa tem uma referência. NEUTRA significa posição livre e não consome o saldo de um jogador. |
| Jogo, ProxyPartida e Partida | O Proxy valida estado, turno, coluna e saldo antes de modificar a partida. A classe real tem construtor restrito ao pacote. |
| Observador, Arbitro e Visao | O árbitro recebe a casa alterada, desconta uma posição e examina os quatro eixos. A tela recebe a visão consolidada da partida após o cálculo da pontuação. |
| Jogador, Humano e Cpu | O método final escolher chama o método abstrato escolherColuna. O padrão Template Method concentra a checagem de turno. |
| Cpu | Minimax com poda alfa-beta de profundidade 4, em uma matriz separada, em segundo plano. O desempate favorece o centro. |

O campo estático privado `Partida.atual` referencia a visão imutável mais recentemente publicada. `Partida.situacao()` e `Partida.casasLivres()` permitem consultá-la sem alterar os valores. Cada instância preserva seu próprio estado. Se houver mais de uma sessão, consulte `jogo.ver()` para obter os dados da sessão específica.

## Verificação

Os 18 testes de `app/src/test/java/br/dev/orbita4/dominio/PartidaTest.java` passaram. Há cenários de ambas as diagonais, sequência de cinco, jogada inválida sem notificação, empate, vitória na última casa, vitória imediata e bloqueio da CPU, reinício e restauração. Um teste também percorre 100 partidas completas com uma semente fixa.

As duas sequências abaixo foram verificadas em emulador Android 8.1 (API 27). Cada número é um toque da pessoa. Espere a CPU antes do próximo toque.

| Toques do humano | Resultado |
| --- | --- |
| 4, 4, 4, 6, 4 | A CPU vence na coluna 2. Restam 32 casas livres. |
| 4, 4, 5, 5, 3, 3, 6 | O humano vence na linha 5. Restam 29 casas livres. |

Partindo de um placar zerado, as duas rodadas terminam em 1 × 1. No emulador, a rotação e a reabertura após encerramento do processo preservaram esse resultado. A execução por USB também foi confirmada em um Samsung Galaxy A05s com Android 15.

## Documentação

A pasta `documentacao` contém a especificação em PDF e Word, com diagramas UML, critérios de aceitação e rastreabilidade. Os arquivos PlantUML editáveis representam as classes, os casos de uso e a sequência de uma jogada. O diagrama de classes editável inclui também as interfaces e os participantes dos padrões de projeto.
