# Sara Is Missing — modificação do APK original

Este repositório deve modificar o jogo original **Sara Is Missing**; não deve substituir o jogo por uma casca Android independente.

O APK original de referência está na release **Sara**, arquivo `sim_version_1-7.apk`. A casca Android criada anteriormente foi uma direção incorreta e foi retirada do código-fonte ativo.

## Objetivo da modificação

Preservar o sistema/interface fictícia original do jogo e trabalhar somente nas remoções solicitadas:
- remover os aplicativos e conteúdos de aplicativo que fazem parte do jogo;
- remover a tela de bloqueio do jogo;
- remover o gesto de manter o dedo pressionado que mostra o círculo/indicador de carregamento;
- preservar a estrutura e a navegação do sistema fictício, sem conectar a lista de aplicativos reais do Android.

## Análise do APK

O workflow `inspect-original-apk.yml` obtém o APK da release original, decodifica os recursos e o bytecode e disponibiliza um relatório para identificar com precisão as telas e os eventos envolvidos. O APK modificado só deve ser publicado depois de validar que deriva do original e mantém o sistema do jogo.

## Observação sobre instalação

Uma versão modificada e assinada novamente pode não instalar como atualização por cima da versão original, porque a assinatura é diferente. Nesse caso, o Android pode exigir a desinstalação da versão original antes da instalação da modificada. A assinatura e a compatibilidade serão verificadas no processo de publicação.
