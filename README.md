# Sara Is Missing — cópia modificada independente

Este projeto reconstrói o APK original do jogo Sara Is Missing e cria uma cópia que pode ser instalada ao lado do original.

## Identidade dos dois aplicativos

- Original: `com.accurve.game23`
- Cópia modificada: `com.accurve.game23.modificado.nova2`

Esta edição de recuperação usa um identificador de pacote Android novo e um certificado de assinatura novo, para evitar conflito com versões modificadas anteriores. O jogo original permanece intacto e pode ser instalado junto dela.

## Modificações na cópia

- Preserva a interface e o sistema fictício do jogo.
- Remove da tela inicial e do dock os ícones/atalhos dos aplicativos fictícios.
- Ignora a tela de bloqueio interna, abrindo a tela inicial original.
- Desativa o gesto de manter pressionado que exibe o círculo/indicador de carregamento.
- Mantém os toques normais.

Os recursos e classes internas que ainda são necessários para estabilidade permanecem no APK; o patch retira os atalhos da interface, não faz a eliminação indiscriminada de bibliotecas e dados internos.

## Construção

O workflow baixa a versão original, verifica seu SHA-256, aplica as alterações, muda o identificador de pacote, recompila, alinha e assina o APK. Antes da publicação confere a integridade ZIP, o alinhamento de 16 KiB, a assinatura, o package ID e o armazenamento sem compressão de todas as bibliotecas JNI.

## Compatibilidade de instalação

O APK final mantém `android:extractNativeLibs="false"` e armazena as bibliotecas `.so` sem compressão, alinhadas em limites de página de 16 KiB. Isso permite que o Android carregue as bibliotecas nativas diretamente do APK, sem depender da extração de arquivos comprimidos durante a instalação. O workflow verifica essa condição, a presença das bibliotecas para as arquiteturas incluídas, a integridade ZIP, o alinhamento e a assinatura. A publicação não depende de emulador.

## Instalação e atualizações

A cópia modificada pode ficar instalada junto do original, pois usa package ID diferente. A nova chave privada é criada no executor do GitHub Actions e não é publicada no repositório. Ela ainda não fica persistida entre compilações; para futuras atualizações sem reinstalação, será necessário armazená-la num Secret protegido do GitHub.
