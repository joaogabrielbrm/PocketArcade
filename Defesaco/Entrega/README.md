# Arquivos para entrega — Defesaço

- `Defesaco.apk`: APK de depuração compilado do projeto Android. Instale no emulador ou em um aparelho Android.
- `Transcricao_Apresentacao.txt`: roteiro de narração em português para a apresentação. Atualize para corresponder literalmente ao áudio final.

O código-fonte Android e o WebService estão na pasta raiz deste projeto. O passo a passo de execução, regras, endpoints e configuração do emulador está em [`../README.md`](../README.md) e [`../backend/README.md`](../backend/README.md).

## Como gravar a apresentação

1. Inicie o WebService com `node backend/server.js` no terminal da raiz do projeto.
2. Em outro terminal, execute `& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" reverse tcp:3000 tcp:3000`.
3. Abra o app no emulador e grave uma partida completa, o resultado, a tela de histórico e uma resposta JSON do endpoint `GET /api/matches`.
4. Mostre também a chamada `POST /api/matches` e explique os cinco campos enviados. Use o roteiro de narração como guia.
5. Salve o vídeo final nesta pasta como `Apresentacao_Defesaco.mp4` e, se alterar a fala, atualize a transcrição para corresponder ao áudio.


O vídeo curto atual (Demonstracao_Historico.webm) mostra a tela do histórico. Ainda é necessário gravar a partida completa com narração para cumprir integralmente o item de apresentação. Consulte STATUS_ENTREGA.txt.

