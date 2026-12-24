# Sara Is Missing — cópia modificada independente

Este projeto reconstrói o APK original do jogo Sara Is Missing e cria uma cópia que pode ser instalada ao lado do original.

## Identidade dos dois aplicativos

- Original: `com.accurve.game23`
- Cópia modificada: `com.accurve.game23.modificado`

A cópia modificada usa um identificador de pacote Android próprio e uma assinatura própria. Portanto, o Android a trata como outro aplicativo, sem exigir que o original seja apagado.

## Modificações na cópia

- Preserva a interface e o sistema fictício do jogo.
- Remove da tela inicial e do dock os ícones/atalhos dos aplicativos fictícios.
- Ignora a tela de bloqueio interna, abrindo a tela inicial original.
- Desativa o gesto de manter pressionado que exibe o círculo/indicador de carregamento.
- Mantém os toques normais.

Os recursos e classes internas que ainda são necessários para estabilidade permanecem no APK; o patch retira os atalhos da interface, não faz a eliminação indiscriminada de bibliotecas e dados internos.

## Construção

O workflow baixa a versão original, verifica seu SHA-256, aplica as alterações, muda o identificador de pacote, recompila, alinha e assina o APK. Antes da publicação confere a integridade ZIP, alinhamento, assinatura e confirma que o package ID é `com.accurve.game23.modificado`, diferente do original.

## Compatibilidade de instalação

O APKTool recompila as bibliotecas JNI nativas e pode comprimi-las. O manifesto define explicitamente `android:extractNativeLibs="true"` para que o Android extraia essas bibliotecas ao instalar. O workflow confere também o manifesto já compilado dentro do APK e verifica a presença das bibliotecas nativas de cada arquitetura. A publicação não depende de emulador: são feitas verificações estáticas de integridade ZIP, alinhamento, assinatura, identificador de pacote e manifesto.

## Instalação e atualizações

A cópia modificada pode ficar instalada junto do original, pois usa package ID diferente. A chave de assinatura desta compilação é privada ao processo de build. Se for gerada uma nova chave numa compilação futura, o Android poderá impedir uma atualização direta da cópia existente; para futuras atualizações sem reinstalação, a chave deve ser mantida de forma persistente e protegida nas configurações de secrets do GitHub.
