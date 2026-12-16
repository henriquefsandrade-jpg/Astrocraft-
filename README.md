# Astrocraft — APK para Android

Este repositório transforma o Astrocraft (o jogo em HTML) num aplicativo Android.
O GitHub monta o APK sozinho toda vez que você envia uma mudança.

## Como gerar o APK

1. Envie **todos** os arquivos desta pasta para um repositório no GitHub, mantendo as pastas
   (principalmente a pasta escondida `.github/workflows`).
2. Abra a aba **Actions** do repositório. O processo **Gerar APK** começa sozinho
   (ou toque em *Gerar APK* → *Run workflow*). Leva uns 3 a 5 minutos.
3. Quando terminar (bolinha verde), abra a aba **Releases** (ou *Code* → *Releases*) e baixe o
   arquivo `Astrocraft-vN.apk` direto no celular. Link fixo da versão mais nova:
   https://github.com/henriquefsandrade-jpg/Astrocraft-/releases/latest/download/Astrocraft.apk
4. Instale. O Android vai pedir para permitir "instalar apps desta fonte" — permita para o navegador/arquivos.

## Atualizar o jogo

Troque o arquivo `app/src/main/assets/index.html` pela versão nova do jogo e envie.
Atenção: na versão nova, a linha do three.js precisa continuar apontando para o arquivo local:
`<script src="three.min.js">` (e não para o endereço da internet), e a fonte também é local (pasta `fontes`).

Cada APK novo sai com um número de versão maior e com a mesma assinatura, então dá para
instalar por cima do antigo **sem perder os mundos salvos**.

## O que tem aqui

- `app/src/main/assets/` — o jogo (`index.html`), o three.js r128 e a fonte Pixelify Sans, tudo local: funciona sem internet.
- `app/src/main/java/.../MainActivity.java` — a tela do app: WebView em tela cheia, deitada, tela sempre acesa,
  e o botão voltar do celular funciona como a tecla Esc do jogo.
- `app/astrocraft.keystore` — a chave que assina o APK (senha `astrocraft`). Serve para uso pessoal.
  Se um dia for publicar na Play Store, crie uma chave nova e guarde fora do repositório.
- `docs/` — a mesma versão do jogo para jogar no navegador (GitHub Pages). Ao atualizar, troque também `docs/index.html` e suba o número em `docs/sw.js`.
- `.github/workflows/apk.yml` — as instruções que o GitHub segue para montar o APK.
