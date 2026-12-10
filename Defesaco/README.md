# Defesaço — Android

Jogo de pênaltis feito para Android Studio, em Java e layouts XML. O projeto inclui o app Android e o WebService JSON local que recebe e consulta o histórico das partidas.

## Abrir e executar

1. No Android Studio, selecione **Open** e escolha esta pasta, a que contém `settings.gradle.kts`.
2. Aguarde a sincronização do Gradle e inicie um emulador Android.
3. Abra o Terminal integrado do Android Studio. Na raiz do projeto, execute `node backend/server.js` e deixe esse terminal aberto.
4. Abra uma segunda aba de Terminal e crie o túnel do emulador para o computador:

   ```powershell
   & "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" reverse tcp:3000 tcp:3000
   ```

5. Execute a configuração `app` no emulador. O app acessa o servidor por `http://127.0.0.1:3000/api/matches`. Repita o comando `adb reverse` sempre que reiniciar o emulador.

O servidor usa apenas Node.js 18 ou superior e módulos nativos, sem `npm install`. Ele salva as partidas em `backend/matches.json`, arquivo que fica fora do Git.

## Jogo

Digite um apelido e defenda os chutes por 30 segundos. Cada defesa vale 10 pontos e sequências de três ou mais defesas valem 15. A pista mostra a direção indicada pelo corpo do batedor, mas pode ser uma finta; o lado real do chute só aparece depois da defesa. Há poucos segundos para reagir, com o tempo diminuindo durante a partida. Errar ou deixar o tempo da jogada acabar desconta pontos, com penalidades maiores nas rodadas avançadas. O recorde pessoal fica salvo no aparelho com `SharedPreferences`, mesmo se o WebService estiver desligado. Ao terminar, o app envia a partida com apelido, data, pontos, duração e indicador de novo recorde.

Na tela **Histórico de Jogadas**, os dados vêm do `GET /api/matches`. É possível ver as dez partidas mais recentes e o top 10, com as três maiores pontuações destacadas. O endpoint também aceita resultados por `POST /api/matches`.

## Arquivos principais

- `app/`: aplicativo Android em Java e XML.
- `backend/server.js`: WebService HTTP com persistência JSON em arquivo.
- `backend/README.md`: detalhes dos endpoints e configuração para dispositivo físico.

## Entrega

Os arquivos de entrega estão em Entrega/: APK compilado, roteiro de narração/transcrição e instruções para gravar a apresentação. O repositório Git contém o código-fonte e a documentação; a pasta Entrega não publica o APK nem o vídeo no Git.

