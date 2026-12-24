# Sara Is Missing — cópia modificada independente

Este projeto reconstrói o APK original do jogo Sara Is Missing e cria uma cópia que pode ser instalada ao lado do original.

## Identidade dos dois aplicativos

- Original: `com.accurve.game23`
- Cópia modificada: `com.accurve.game23.modificado.nova`

O identificador da cópia modificada permanece fixo em `com.accurve.game23.modificado.nova`, o mesmo da Build 15. O certificado esperado também é fixo: SHA-256 `9d96f65902f033352940d810accb99605ed2ae3912d533abb0a5301f9fe4c4b9`. O workflow não cria chaves automaticamente; ele só assina se receber o keystore persistente da Build 15 pelos GitHub Actions Secrets e interrompe a publicação se o certificado não coincidir.

## Modificações na cópia

- Preserva a interface e o sistema fictício do jogo.
- Remove da tela inicial e do dock os ícones/atalhos dos aplicativos fictícios.
- Ignora a tela de bloqueio interna, abrindo a tela inicial original.
- Desativa o gesto de manter pressionado que exibe o círculo/indicador de carregamento.
- Mantém os toques normais.

Os recursos e classes internas que ainda são necessários para estabilidade permanecem no APK; o patch retira os atalhos da interface, não faz a eliminação indiscriminada de bibliotecas e dados internos.

## Construção

O workflow baixa a versão original e a Build 15, verifica seus hashes/certificado, aplica as alterações, recompila e alinha o APK. A assinatura é feita exclusivamente com o keystore fixo fornecido pelos segredos `SARA_SIGNING_KEYSTORE_BASE64`, `SARA_SIGNING_STORE_PASSWORD`, `SARA_SIGNING_KEY_ALIAS` e `SARA_SIGNING_KEY_PASSWORD`. Ele confere se o certificado final é exatamente o SHA-256 da Build 15 e testa a atualização da própria Build 15 no emulador Android 14. Se os segredos estiverem ausentes ou a assinatura for diferente, a compilação falha e não publica um APK com uma nova chave.

## Compatibilidade de instalação

O APK final mantém `android:extractNativeLibs="false"` e armazena as bibliotecas `.so` sem compressão, alinhadas em limites de página de 16 KiB. Isso permite que o Android carregue as bibliotecas nativas diretamente do APK, sem depender da extração de arquivos comprimidos durante a instalação. O workflow verifica essa condição, a presença das bibliotecas para as arquiteturas incluídas, a integridade ZIP, o alinhamento e a assinatura. A publicação não depende de emulador.

## Instalação e atualizações

A cópia modificada pode ficar instalada junto do original, pois usa package ID diferente. A chave privada da Build 15 não foi incluída no artefato nem armazenada pelo workflow original: o runner criou o arquivo temporário `sara-mod-nova.keystore` e o descartou ao terminar. O APK contém somente o certificado público; ele não permite reconstruir a chave privada. Por isso, não é possível recriar a assinatura da Build 15 sem o arquivo de keystore original. Até que o keystore correto seja fornecido e cadastrado nos segredos do GitHub, o workflow bloqueia a assinatura e a publicação, em vez de gerar outra chave.
