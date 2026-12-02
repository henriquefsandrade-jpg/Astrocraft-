# Astrocraft

Jogo de blocos no navegador: construa, sobreviva, viaje às nuvens e ao Planeta C418 e enfrente a Morte no Castelo do Fim.

## O que tem aqui

| Pasta / arquivo | Para que serve |
|---|---|
| `docs/` | O jogo em si (site). É esta pasta que o GitHub Pages publica e que vai dentro do APK. |
| `docs/index.html` | O jogo completo, com o motor 3D e a fonte embutidos (abre sem internet). |
| `docs/manifest.webmanifest`, `docs/sw.js`, `docs/icons/` | Deixam o site instalável como app e funcionando offline. |
| `assets/` | Ícone e tela de abertura usados para gerar o APK. |
| `capacitor.config.json`, `package.json` | Configuração do app Android (Capacitor). |
| `.github/workflows/apk.yml` | Automação que faz o GitHub gerar o APK sozinho. |

## 1. Subir para o GitHub

1. Crie uma conta em github.com (se ainda não tiver).
2. Clique em **New repository**, dê o nome `astrocraft`, deixe **Public** e crie.
3. Na página do repositório, clique em **uploading an existing file**.
4. Arraste **todo o conteúdo** desta pasta (inclusive as pastas `docs`, `assets` e `.github`) e clique em **Commit changes**.
   - A pasta `.github` começa com ponto e pode ficar escondida no seu computador. Se ela não subir, crie no GitHub o arquivo `.github/workflows/apk.yml` (botão **Add file → Create new file**) e cole o conteúdo do arquivo.

## 2. Colocar o site no ar (GitHub Pages)

1. No repositório, vá em **Settings → Pages**.
2. Em **Branch**, escolha `main` e a pasta `/docs`, e clique em **Save**.
3. Em 1 ou 2 minutos o jogo fica no ar em `https://SEU-USUARIO.github.io/astrocraft/`.

No celular, abrindo esse link no Chrome, aparece a opção **Adicionar à tela inicial / Instalar app**.

## 3. Baixar o APK

1. Vá na aba **Actions** do repositório.
2. A automação **Gerar APK** roda sozinha a cada envio (ou clique nela e em **Run workflow**).
3. Espere ficar verde (uns 5 minutos), clique na execução e baixe **Astrocraft-APK** em **Artifacts**.
4. Dentro do .zip baixado está o `Astrocraft.apk`. Passe para o celular e instale (o Android pede para permitir "instalar apps desconhecidos").

O app abre em tela cheia e na horizontal, e funciona sem internet.

## Atualizar o jogo

Envie o `docs/index.html` novo por cima do antigo. O site atualiza sozinho e um APK novo é gerado.
Para os jogadores do site receberem a versão nova mais rápido, troque `astrocraft-v1` por `astrocraft-v2` (e assim por diante) no arquivo `docs/sw.js`.

## Observações

- O APK gerado é de teste (assinado com chave de depuração): serve para instalar e distribuir direto. Para publicar na Google Play é preciso gerar uma versão assinada com uma chave sua.
- Os mundos salvos ficam no aparelho (no navegador ou no app) e não passam de um para o outro sozinhos; use exportar/importar mundo no jogo.
- O modo de 2 jogadores funciona só no link do artefato do Claude por enquanto.
