const CACHE_NAME = 'stock-pro-lubumbashi-v2-clean';

// Minimal essentials only (under 50KB total, no heavy bundles cached)
const ASSETS_TO_CACHE = [
  '/',
  '/index.html',
  '/manifest.json',
  '/icon.svg'
];

self.addEventListener('install', (event) => {
  self.skipWaiting();
  event.waitUntil(
    caches.open(CACHE_NAME).then((cache) => {
      return cache.addAll(ASSETS_TO_CACHE);
    })
  );
});

self.addEventListener('activate', (event) => {
  // Purge ALL previous heavy caches to liberate browser memory completely
  event.waitUntil(
    caches.keys().then((keys) => {
      return Promise.all(
        keys.map((key) => caches.delete(key))
      );
    }).then(() => self.clients.claim())
  );
});

// Cache-first for icons and manifest only; network-first for everything else
self.addEventListener('fetch', (event) => {
  const url = new URL(event.request.url);

  // Never cache API calls or downloads
  if (url.pathname.startsWith('/api') || url.pathname.startsWith('/downloads')) {
    return;
  }

  // Network first with fallback to cache
  event.respondWith(
    fetch(event.request)
      .catch(() => caches.match(event.request))
  );
});

// Listener to clear all browser caches on demand
self.addEventListener('message', (event) => {
  if (event.data && event.data.action === 'CLEAR_CACHE') {
    caches.keys().then((keys) => {
      return Promise.all(keys.map((key) => caches.delete(key)));
    }).then(() => {
      if (event.ports && event.ports[0]) {
        event.ports[0].postMessage({ success: true });
      }
    });
  }
});
