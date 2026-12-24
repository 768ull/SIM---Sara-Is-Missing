# Sara Is Missing — APK original modificado

Este repositório modifica o APK original do jogo; não cria um launcher Android ou uma aplicação substituta.

## Modificações solicitadas

A base é o APK original `sim_version_1-7.apk`, publicado na release `Sara`. A build modificada preserva o sistema fictício, a interface original e a engine do jogo, com estas alterações:
- os ícones/atalhos dos aplicativos fictícios deixam de aparecer e de poder ser abertos na tela inicial;
- a tela de bloqueio/deslize para desbloquear é ignorada, levando diretamente à tela inicial original;
- o gesto de manter o dedo pressionado e o círculo/indicador de espera são desativados;
- os toques normais continuam sendo processados pelo jogo.

O patch mantém as referências internas dos objetos de aplicativo para evitar quebrar o estado e os scripts originais, mas não os anexa à interface visível.

## Compilação e verificações

O GitHub Actions baixa o APK original e confere seu SHA-256, decodifica com APKTool, aplica o patch, recompila, alinha e assina. Antes de publicar, verifica o ZIP, a assinatura, o package ID `com.accurve.game23` e a presença dos assets e bibliotecas originais.

## Instalação

O APK modificado é assinado com uma chave diferente da assinatura oficial original. Se a versão original já estiver instalada, o Android poderá exigir que ela seja desinstalada antes da instalação da versão modificada. Faça backup dos dados do jogo antes de desinstalar. As futuras versões também poderão exigir nova instalação caso a chave temporária de assinatura seja renovada pelo CI.
