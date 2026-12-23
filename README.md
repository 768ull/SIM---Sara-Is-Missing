# SIM — Sara Is Missing | Casca Android

Este repositório contém um projeto Android nativo criado do zero. A pasta principal não continha um projeto Android; existe, porém, o APK original sim_version_1-7.apk na release Sara. Esta entrega é uma casca independente e ainda não modifica o APK original.

## O que esta casca faz

- Abre diretamente em uma tela inicial vazia, sem uma tela de bloqueio criada pelo próprio aplicativo.
- Mantém uma gaveta simples que lista aplicativos Android que oferecem um atalho de inicialização.
- Abre um aplicativo com um único toque.
- Não implementa toque prolongado, GestureDetector de pressão longa, círculo de carregamento ou indicador de progresso.
- Não inclui os aplicativos, arquivos, diálogos, mensagens, vídeos ou outros conteúdos narrativos do jogo original.

## Limites importantes do Android

Um APK comum não pode desinstalar aplicativos de sistema ou de terceiros do aparelho e não pode desativar a tela de bloqueio segura do Android. A lista de aplicativos desta casca apenas permite iniciar os aplicativos que já estão instalados; ela não altera os pacotes do dispositivo.

A atividade também pode ser escolhida como aplicativo de Tela inicial (HOME). Isso substitui a interface de launcher quando o usuário seleciona essa opção nas configurações do Android, mas não remove a tela de bloqueio do sistema.

Compatibilidade mínima: Android 7.0 (API 24) ou superior.

## Tecnologia de compilação

- Android compileSdk: 37
- Android targetSdk: 35
- minSdk: 24
- Android Gradle Plugin: 9.5.0
- Gradle: 9.6.0
- JDK: 17
- AndroidX Activity: 1.13.1
- AndroidX Core: 1.20.0
- AndroidX Core SplashScreen: 1.2.0

## Gerar APK

O GitHub Actions compila automaticamente uma versão assinada e instalável quando há um push na branch main ou quando o workflow é iniciado manualmente.

- Arquivo: app/build/outputs/apk/release/app-release.apk
- Artefato do workflow: SIM-Casca-installable-APK
- GitHub Releases: cada compilação publica uma versão de pré-lançamento com o APK.

A assinatura é feita com a chave de depuração disponível no runner do CI. Isso permite instalar o APK publicado, mas uma compilação futura pode exigir desinstalar a versão anterior caso o runner gere outra chave. Para atualizações sem desinstalação, é necessária uma chave privada persistente configurada com segurança.

## Próxima etapa para modificar o jogo original

Para alterar o jogo Sara Is Missing original — em vez de manter uma casca separada — será necessário analisar e decompilar o APK sim_version_1-7.apk da release Sara ou obter o projeto-fonte correspondente. O projeto desta casca não altera a mecânica interna do APK original.
