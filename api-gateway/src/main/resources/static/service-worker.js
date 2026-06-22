const CACHE_VERSION = "banco-ipn-microservicios-v2";
const APP_SHELL = [
    "/",
    "/index.html",
    "/offline.html",
    "/css/style.css",
    "/js/app.js",
    "/manifest.webmanifest",
    "/icons/icon-192.png",
    "/icons/icon-512.png",
    "/icons/maskable-512.png",
    "/icons/apple-touch-icon.png"
];

self.addEventListener("install", event => {
    event.waitUntil(
        caches.open(CACHE_VERSION)
            .then(cache => cache.addAll(APP_SHELL))
            .then(() => self.skipWaiting())
    );
});

self.addEventListener("activate", event => {
    event.waitUntil(
        caches.keys()
            .then(keys => Promise.all(
                keys
                    .filter(key => key !== CACHE_VERSION)
                    .map(key => caches.delete(key))
            ))
            .then(() => self.clients.claim())
    );
});

self.addEventListener("fetch", event => {
    const request = event.request;
    const url = new URL(request.url);

    if (request.method !== "GET") {
        return;
    }

    // La API bancaria nunca se guarda en caché. Sus datos dinámicos se manejan
    // desde la aplicación y una copia de solo lectura se conserva en localStorage.
    if (url.origin === self.location.origin && url.pathname.startsWith("/api/")) {
        return;
    }

    if (request.mode === "navigate") {
        event.respondWith(
            fetch(request)
                .then(response => {
                    const copy = response.clone();
                    caches.open(CACHE_VERSION).then(cache => cache.put("/index.html", copy));
                    return response;
                })
                .catch(async () => {
                    return (await caches.match("/index.html")) || (await caches.match("/offline.html"));
                })
        );
        return;
    }

    if (url.origin === self.location.origin) {
        event.respondWith(
            caches.match(request).then(cached => {
                if (cached) {
                    event.waitUntil(
                        fetch(request)
                            .then(response => {
                                if (response.ok) {
                                    return caches.open(CACHE_VERSION)
                                        .then(cache => cache.put(request, response.clone()));
                                }
                            })
                            .catch(() => undefined)
                    );
                    return cached;
                }

                return fetch(request)
                    .then(response => {
                        if (response.ok) {
                            const copy = response.clone();
                            caches.open(CACHE_VERSION).then(cache => cache.put(request, copy));
                        }
                        return response;
                    })
                    .catch(() => caches.match("/offline.html"));
            })
        );
    }
});
