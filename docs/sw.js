// Service worker do Astrocraft: guarda o jogo para abrir offline e busca a versão nova em segundo plano.
// Ao publicar uma atualização, troque o número da versão abaixo.
const CACHE = 'astrocraft-v3';
const FILES = ['./', './index.html', './three.min.js', './fontes/pixelify-sans-latin-400-normal.woff2', './fontes/pixelify-sans-latin-600-normal.woff2', './fontes/pixelify-sans-latin-700-normal.woff2', './manifest.webmanifest', './icons/icon-192.png', './icons/icon-512.png', './icons/maskable-512.png', './icons/apple-touch-icon.png'];

self.addEventListener('install', e => {
  e.waitUntil(caches.open(CACHE).then(c => c.addAll(FILES)).then(() => self.skipWaiting()));
});
self.addEventListener('activate', e => {
  e.waitUntil(caches.keys().then(ks => Promise.all(ks.filter(k => k !== CACHE).map(k => caches.delete(k)))).then(() => self.clients.claim()));
});
// responde com o que está guardado e atualiza a cópia pela rede ao mesmo tempo
self.addEventListener('fetch', e => {
  if (e.request.method !== 'GET' || new URL(e.request.url).origin !== location.origin) return;
  e.respondWith(caches.open(CACHE).then(async c => {
    const hit = await c.match(e.request, {ignoreSearch: true});
    const net = fetch(e.request).then(r => { if (r && r.ok) c.put(e.request, r.clone()); return r; }).catch(() => hit);
    return hit || net;
  }));
});
