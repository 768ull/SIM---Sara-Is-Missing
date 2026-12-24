# Sara Is Missing — cópia modificada independente

Este projeto reconstrói o APK original do jogo Sara Is Missing e cria uma cópia que pode ser instalada ao lado do original.

## Identidade dos dois aplicativos

- Original: `com.accurve.game23`
- Cópia modificada: `com.accurve.game23.modificado.nova5`

Esta é uma nova edição com assinatura permanente própria, pois a chave privada da Build 15 não foi preservada. O package ID desta edição é `com.accurve.game23.modificado.nova5`, diferente da Build 15, para permitir que as duas fiquem instaladas simultaneamente. O certificado SHA-256 fixo desta nova edição é `7c3c698bf48a7671b3d2a65de28d7bb35404c8f91b93bfde1a29a71f841ce244`. As próximas versões usarão exatamente o mesmo keystore e o workflow rejeitará qualquer certificado diferente.

## Modificações na cópia

- Preserva a interface e o sistema fictício do jogo.
- Remove da tela inicial e do dock os ícones/atalhos dos aplicativos fictícios.
- Oculta a tela visual de inicialização/carregamento, mantendo o carregamento interno dos recursos.
- Mantém a tela de bloqueio original e o botão de destravar; depois do toque, abre a tela inicial modificada.
- Desativa o gesto de manter pressionado que exibe o círculo/indicador de carregamento.
- Mantém os toques normais.

Os recursos e classes internas que ainda são necessários para estabilidade permanecem no APK; o patch retira os atalhos da interface, não faz a eliminação indiscriminada de bibliotecas e dados internos.

## Construção

O workflow baixa a versão original e a Build 15, verifica os artefatos, aplica as alterações, recompila, compacta as bibliotecas nativas e alinha o APK. A assinatura desta nova edição é feita com o keystore permanente fornecido pelos segredos `SARA_SIGNING_KEYSTORE_BASE64`, `SARA_SIGNING_KEYSTORE_PASSWORD`, `SARA_SIGNING_KEY_ALIAS` e `SARA_SIGNING_KEY_PASSWORD`. O certificado final precisa ser exatamente `7c3c698bf48a7671b3d2a65de28d7bb35404c8f91b93bfde1a29a71f841ce244`. O workflow é iniciado manualmente depois que os quatro segredos forem cadastrados e falha sem publicar APK se estiverem ausentes ou divergentes.

## Compatibilidade de instalação

O APK final usa `android:extractNativeLibs="true"` e bibliotecas `.so` compactadas, permitindo que o instalador padrão do Android extraia as bibliotecas durante a instalação. A rotina de carregamento continua ativa, mas o desenho da tela de abertura é suprimido; quando os recursos terminam de carregar, o jogo mostra sua tela de bloqueio original com o botão de destravar. O workflow verifica essa configuração, a presença das bibliotecas para as arquiteturas incluídas, a integridade ZIP, o alinhamento e a assinatura. O teste do emulador usa instalação sem modo incremental para se aproximar do fluxo normal do instalador do telefone.

## Instalação e atualizações

A nova edição `nova5` pode ficar instalada junto do aplicativo original e da Build 15, pois usa um identificador de pacote diferente. Ela não é uma atualização sobre a Build 15: a chave privada antiga foi descartada pelo workflow original e não pode ser recuperada do APK. Esta edição inicia uma identidade de assinatura permanente nova; as próximas versões com o mesmo package ID usarão o mesmo keystore. Faça backup seguro do arquivo JKS e mantenha os quatro segredos no GitHub. Nunca publique o JKS ou o conteúdo Base64 no repositório.

**Importante:** baixar o arquivo de segredos não cadastra os valores automaticamente no GitHub. É necessário criar manualmente os quatro Repository secrets em Settings → Secrets and variables → Actions antes de executar o workflow. O workflow agora verifica isso no início, antes de reconstruir o APK.
