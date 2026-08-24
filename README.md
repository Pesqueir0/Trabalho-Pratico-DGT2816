# Doma Assistente — Wear OS

Aplicativo Wear OS desenvolvido para o trabalho prático da disciplina **DGT2816 — Interação com sensores de smartphones e wearables**. A solução atende ao cenário da empresa Doma, oferecendo assistência por áudio, comandos de voz, alertas de segurança e leitura opcional de notificações.

## Funcionalidades

- Detecção do alto-falante integrado com `AudioDeviceInfo.TYPE_BUILTIN_SPEAKER`.
- Detecção de fones Bluetooth A2DP, SCO e Bluetooth Low Energy.
- Atualização automática da tela ao conectar ou remover uma saída de áudio, usando `AudioDeviceCallback`.
- Atalho para as configurações Bluetooth do relógio.
- Síntese de voz em português com `TextToSpeech`.
- Leitura da mensagem mais recente.
- Ditado de uma nova mensagem pelo comando “ditar mensagem ...”.
- Comandos de voz para mensagem, alerta, instruções, Bluetooth e notificações.
- Alerta de segurança falado, acompanhado de vibração.
- Leitura automática e opcional de novas notificações com `NotificationListenerService`.
- Interface rolável, com contraste alto e controles grandes para telas redondas.
- Fundo fotográfico personalizado com a imagem do cachorro e camada de contraste para manter a legibilidade.
- Tela de entrada com a foto do cachorro e ação “Desbloquear”, seguida pela tela do Doma Assistente.

## Requisitos técnicos

- Android Studio com suporte ao Android Gradle Plugin 9.3.2.
- JDK 17 ou superior (o JDK integrado do Android Studio é recomendado).
- Android SDK 36 para compilar.
- Emulador ou relógio Wear OS com API 30 ou superior.
- Para seguir exatamente o roteiro da atividade: **Wear OS Small Round, API 30**.

O projeto usa Java 17, `minSdk 30`, `targetSdk 36` e não depende de bibliotecas externas de interface.

## Como abrir no Android Studio

1. Abra o Android Studio.
2. Selecione **Open**.
3. Escolha a pasta raiz `Trabalho Pratico - DGT2816`, não apenas a pasta `app`.
4. Aguarde a sincronização do Gradle.
5. Se o Android Studio solicitar o SDK 36, aceite a instalação.
6. Em **Tools > Device Manager**, crie ou selecione um dispositivo **Wear OS Small Round**.
7. Escolha uma imagem Wear OS de API 30 ou superior e clique em **Run**.

O wrapper do Gradle está incluído. Também é possível compilar no terminal do Windows:

```powershell
.\gradlew.bat assembleDebug
```

O APK de depuração será gerado em `build-android-studio/app/outputs/apk/debug/app-debug.apk`. Essa pasta é exclusiva da configuração final do Android Studio e não reutiliza os diretórios temporários de verificação.

## Como usar

- **Desbloquear:** na primeira tela, toque na foto ou no botão para entrar no Doma Assistente.
- **Ouvir mensagem:** lê a mensagem armazenada no relógio.
- **Comando de voz:** na primeira vez, autorize o microfone. Exemplos:
  - “ler mensagem”;
  - “ditar mensagem reunião às quinze horas”;
  - “alerta” ou “emergência”;
  - “instruções” ou “ajuda”;
  - “Bluetooth”;
  - “ativar notificações” ou “desativar notificações”.
- **Alerta de segurança:** vibra e reproduz orientações de emergência.
- **Conectar Bluetooth:** abre diretamente as configurações Bluetooth.
- **Acesso às notificações:** abre a autorização especial do sistema.
- **Alternar leitura automática:** ativa ou desativa a leitura por voz; a autorização de acesso também precisa estar concedida.

Alguns emuladores não trazem um mecanismo de reconhecimento de voz ou uma voz em português instalados. Nessa situação, teste em um relógio real ou instale os componentes de fala no emulador.

## Estrutura do projeto

- `MainActivity.java`: tela, permissões e coordenação das ações.
- `UnlockActivity.java`: tela inicial com a foto do cachorro e navegação para o assistente.
- `AudioHelper.java`: enumeração e monitoramento dinâmico das saídas de áudio.
- `SpeechHelper.java`: síntese de voz em português.
- `CommandInterpreter.java`: interpretação determinística dos comandos falados.
- `DomaNotificationListenerService.java`: leitura opcional de notificações.
- `activity_main.xml`: interface acessível para Wear OS.
- `documentacao/Relatorio_Doma_Assistente.pdf`: relatório pronto para inclusão no repositório.
- `documentacao/capturas/`: capturas reais da execução no emulador Wear OS 3/API 30.

## Verificação realizada

O projeto foi instalado e iniciado com sucesso em um emulador **Wear OS 3, API 30, Small Round**. Também foram executados:

```powershell
.\gradlew.bat assembleDebug
.\gradlew.bat lintDebug
```

Resultado: compilação concluída, APK gerado e Android Lint sem erros.

## Entrega pelo Git

O repositório Git local já foi criado na branch `main`, com um commit inicial. Antes de publicar, preencha `ALUNO` e `MATRICULA` no começo de `documentacao/gerar_relatorio.py`, execute `python documentacao/gerar_relatorio.py` para atualizar o PDF e faça um novo commit. Depois, crie um repositório remoto na plataforma escolhida e execute, na raiz do projeto:

```powershell
git add .
git commit -m "Preencher identificação do aluno"
git remote add origin URL_DO_SEU_REPOSITORIO
git push -u origin main
```

Compartilhe o link do repositório com o tutor na Sala de Aula Virtual.
