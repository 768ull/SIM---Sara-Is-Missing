# Sara Is Missing — cópia modificada independente

Este projeto reconstrói o APK original do jogo Sara Is Missing e cria uma cópia que pode ser instalada ao lado do original.

## Identidade dos dois aplicativos

- Original: `com.accurve.game23`
- Cópia modificada: `com.accurve.game23.modificado.nova3`

Esta é uma nova edição com assinatura permanente própria, pois a chave privada da Build 15 não foi preservada. O package ID desta edição é `com.accurve.game23.modificado.nova3`, diferente da Build 15, para permitir que as duas fiquem instaladas simultaneamente. O certificado SHA-256 fixo desta nova edição é `9e9c3b8c6d655a8d52db5cf6d81b5b214803f612b548c1aadff87fabc5495ee6`. As próximas versões usarão exatamente o mesmo keystore e o workflow rejeitará qualquer certificado diferente.

## Modificações na cópia

- Preserva a interface e o sistema fictício do jogo.
- Remove da tela inicial e do dock os ícones/atalhos dos aplicativos fictícios.
- Ignora a tela de bloqueio interna, abrindo a tela inicial original.
- Desativa o gesto de manter pressionado que exibe o círculo/indicador de carregamento.
- Mantém os toques normais.

Os recursos e classes internas que ainda são necessários para estabilidade permanecem no APK; o patch retira os atalhos da interface, não faz a eliminação indiscriminada de bibliotecas e dados internos.

## Construção

O workflow baixa a versão original e a Build 15, verifica os artefatos, aplica as alterações, recompila e alinha o APK. A assinatura desta nova edição é feita com o keystore permanente fornecido pelos segredos `SARA_SIGNING_KEYSTORE_BASE64`, `SARA_SIGNING_STORE_PASSWORD`, `SARA_SIGNING_KEY_ALIAS` e `SARA_SIGNING_KEY_PASSWORD`. O certificado final precisa ser exatamente `9e9c3b8c6d655a8d52db5cf6d81b5b214803f612b548c1aadff87fabc5495ee6`. O workflow é iniciado manualmente depois que esses quatro segredos forem cadastrados e falha sem publicar APK se estiverem ausentes ou divergentes. Se os segredos estiverem ausentes ou a assinatura for diferente, a compilação falha e não publica um APK com uma nova chave.

## Compatibilidade de instalação

O APK final mantém `android:extractNativeLibs="false"` e armazena as bibliotecas `.so` sem compressão, alinhadas em limites de página de 16 KiB. Isso permite que o Android carregue as bibliotecas nativas diretamente do APK, sem depender da extração de arquivos comprimidos durante a instalação. O workflow verifica essa condição, a presença das bibliotecas para as arquiteturas incluídas, a integridade ZIP, o alinhamento e a assinatura. A publicação não depende de emulador.

## Instalação e atualizações

A nova edição `nova3` pode ficar instalada junto do aplicativo original e da Build 15, pois usa um identificador de pacote diferente. Ela não é uma atualização sobre a Build 15: a chave privada antiga foi descartada pelo workflow original e não pode ser recuperada do APK. Esta edição inicia uma identidade de assinatura permanente nova; as próximas versões com o mesmo package ID usarão o mesmo keystore. Faça backup seguro do arquivo JKS e mantenha seus quatro segredos no GitHub. Nunca publique o JKS ou o conteúdo Base64 no repositório.