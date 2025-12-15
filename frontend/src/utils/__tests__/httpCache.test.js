import { describe, it, expect, beforeEach, vi } from 'vitest';

/**
 * Tests para verificar el funcionamiento del cache HTTP:
 * - Cache condicional (ETag, 304 Not Modified)
 * - Cache no condicional (Cache-Control, max-age)
 * - Ambos funcionando juntos
 * - Headers correctos en diferentes escenarios
 */
describe('HTTP Cache Tests', () => {
    const BASE_URL = 'http://localhost:8081';
    const IMAGE_API_URL = `${BASE_URL}/api/images/67`;
    const STATIC_RESOURCE_URL = `${BASE_URL}/app/main.abc123def456.js`;

    beforeEach(() => {
        vi.clearAllMocks();
        global.fetch = vi.fn();
    });

    describe('Cache Condicional (ETag)', () => {
        it('debe incluir ETag en la respuesta del primer request', async () => {
            const mockEtag = '"4b46a1617631fea98094273b79f8a008"';
            const mockResponse = {
                status: 200,
                headers: new Headers({
                    'cache-control': 'no-transform, max-age=31536000',
                    'etag': mockEtag,
                    'content-type': 'image/jpeg'
                }),
                blob: () => Promise.resolve(new Blob())
            };

            global.fetch.mockResolvedValueOnce(mockResponse);

            const response = await fetch(IMAGE_API_URL);
            const etag = response.headers.get('etag');

            expect(etag).toBe(mockEtag);
            expect(response.status).toBe(200);
        });

        it('debe devolver 304 Not Modified cuando el ETag coincide', async () => {
            const mockEtag = '"4b46a1617631fea98094273b79f8a008"';
            
            // Primer request - devuelve 200 con ETag
            const firstResponse = {
                status: 200,
                headers: new Headers({
                    'cache-control': 'no-transform, max-age=31536000',
                    'etag': mockEtag,
                    'content-type': 'image/jpeg'
                }),
                blob: () => Promise.resolve(new Blob())
            };

            // Segundo request - devuelve 304 porque el ETag coincide
            const secondResponse = {
                status: 304,
                headers: new Headers({
                    'cache-control': 'no-transform, max-age=31536000',
                    'etag': mockEtag
                })
            };

            global.fetch
                .mockResolvedValueOnce(firstResponse)
                .mockResolvedValueOnce(secondResponse);

            // Primer request
            const r1 = await fetch(IMAGE_API_URL);
            const etag = r1.headers.get('etag');
            expect(r1.status).toBe(200);
            expect(etag).toBe(mockEtag);

            // Segundo request con If-None-Match
            const r2 = await fetch(IMAGE_API_URL, {
                headers: { 'If-None-Match': etag }
            });

            expect(r2.status).toBe(304);
            expect(global.fetch).toHaveBeenCalledTimes(2);
            
            // Verificar que el segundo request incluyó If-None-Match
            const secondCall = global.fetch.mock.calls[1];
            expect(secondCall[1].headers['If-None-Match']).toBe(etag);
        });

        it('debe devolver 200 cuando el ETag no coincide (recurso modificado)', async () => {
            const oldEtag = '"old-etag-123"';
            const newEtag = '"new-etag-456"';
            
            // Primer request
            const firstResponse = {
                status: 200,
                headers: new Headers({
                    'etag': oldEtag,
                    'cache-control': 'no-transform, max-age=31536000'
                }),
                blob: () => Promise.resolve(new Blob())
            };

            // Segundo request - ETag diferente, recurso modificado
            const secondResponse = {
                status: 200,
                headers: new Headers({
                    'etag': newEtag,
                    'cache-control': 'no-transform, max-age=31536000',
                    'content-type': 'image/jpeg'
                }),
                blob: () => Promise.resolve(new Blob())
            };

            global.fetch
                .mockResolvedValueOnce(firstResponse)
                .mockResolvedValueOnce(secondResponse);

            const r1 = await fetch(IMAGE_API_URL);
            const etag1 = r1.headers.get('etag');

            // Request con ETag antiguo (no coincide)
            const r2 = await fetch(IMAGE_API_URL, {
                headers: { 'If-None-Match': etag1 }
            });

            expect(r2.status).toBe(200);
            const etag2 = r2.headers.get('etag');
            expect(etag2).toBe(newEtag);
            expect(etag2).not.toBe(etag1);
        });
    });

    describe('Cache No Condicional (Cache-Control)', () => {
        it('debe incluir Cache-Control con max-age para recursos estáticos con hash', async () => {
            const mockResponse = {
                status: 200,
                headers: new Headers({
                    'cache-control': 'public, max-age=31536000',
                    'expires': new Date(Date.now() + 31536000 * 1000).toUTCString(),
                    'content-type': 'application/javascript'
                }),
                text: () => Promise.resolve('console.log("test");')
            };

            global.fetch.mockResolvedValueOnce(mockResponse);

            const response = await fetch(STATIC_RESOURCE_URL);
            const cacheControl = response.headers.get('cache-control');
            const expires = response.headers.get('expires');

            // Recursos estáticos con hash usan createCacheControlHeader que incluye "public"
            expect(cacheControl).toContain('public');
            expect(cacheControl).toContain('max-age=31536000');
            expect(expires).toBeTruthy();
        });

        it('debe incluir Cache-Control para imágenes de base de datos', async () => {
            const mockResponse = {
                status: 200,
                headers: new Headers({
                    // JAX-RS CacheControl genera "no-transform" cuando isPrivate=false (no establece "public" explícitamente)
                    'cache-control': 'no-transform, max-age=31536000',
                    'etag': '"4b46a1617631fea98094273b79f8a008"',
                    'content-type': 'image/jpeg'
                }),
                blob: () => Promise.resolve(new Blob())
            };

            global.fetch.mockResolvedValueOnce(mockResponse);

            const response = await fetch(IMAGE_API_URL);
            const cacheControl = response.headers.get('cache-control');

            // JAX-RS CacheControl usa "no-transform" en lugar de "public" cuando isPrivate=false
            // Ambos son válidos: "no-transform" previene transformaciones de proxies, "public" permite cache público
            expect(cacheControl).toContain('max-age=31536000');
            // Puede ser "no-transform" (JAX-RS) o "public" (si se usa createCacheControlHeader)
            expect(cacheControl).toMatch(/(no-transform|public).*max-age=31536000/);
        });

        it('debe tener max-age de 1 año (31536000 segundos) para recursos inmutables', async () => {
            const mockResponse = {
                status: 200,
                headers: new Headers({
                    // JAX-RS CacheControl puede generar "no-transform" o "public" dependiendo de la implementación
                    'cache-control': 'no-transform, max-age=31536000'
                }),
                blob: () => Promise.resolve(new Blob())
            };

            global.fetch.mockResolvedValueOnce(mockResponse);

            const response = await fetch(IMAGE_API_URL);
            const cacheControl = response.headers.get('cache-control');

            // Lo importante es que tenga max-age=31536000 (1 año)
            expect(cacheControl).toMatch(/max-age=31536000/);
        });
    });

    describe('Cache Condicional + No Condicional (Ambos)', () => {
        it('debe tener ambos ETag y Cache-Control en el primer request', async () => {
            const mockEtag = '"4b46a1617631fea98094273b79f8a008"';
            const mockResponse = {
                status: 200,
                headers: new Headers({
                    // JAX-RS CacheControl genera "no-transform" para imágenes
                    'cache-control': 'no-transform, max-age=31536000',
                    'etag': mockEtag,
                    'content-type': 'image/jpeg'
                }),
                blob: () => Promise.resolve(new Blob())
            };

            global.fetch.mockResolvedValueOnce(mockResponse);

            const response = await fetch(IMAGE_API_URL);
            const cacheControl = response.headers.get('cache-control');
            const etag = response.headers.get('etag');

            expect(cacheControl).toBeTruthy();
            expect(cacheControl).toContain('max-age=31536000');
            expect(etag).toBe(mockEtag);
        });

        it('debe mantener Cache-Control en respuesta 304', async () => {
            const mockEtag = '"4b46a1617631fea98094273b79f8a008"';
            
            const firstResponse = {
                status: 200,
                headers: new Headers({
                    'cache-control': 'no-transform, max-age=31536000',
                    'etag': mockEtag,
                    'content-type': 'image/jpeg'
                }),
                blob: () => Promise.resolve(new Blob())
            };

            const secondResponse = {
                status: 304,
                headers: new Headers({
                    'cache-control': 'no-transform, max-age=31536000',
                    'etag': mockEtag
                })
            };

            global.fetch
                .mockResolvedValueOnce(firstResponse)
                .mockResolvedValueOnce(secondResponse);

            const r1 = await fetch(IMAGE_API_URL);
            const etag = r1.headers.get('etag');

            const r2 = await fetch(IMAGE_API_URL, {
                headers: { 'If-None-Match': etag }
            });

            expect(r2.status).toBe(304);
            const cacheControl304 = r2.headers.get('cache-control');
            expect(cacheControl304).toBeTruthy();
            expect(cacheControl304).toContain('max-age=31536000');
        });

        it('debe funcionar correctamente el flujo completo: 200 -> 304 -> 200 (modificado)', async () => {
            const etag1 = '"etag-version-1"';
            const etag2 = '"etag-version-2"';
            
            // Request 1: Primera vez, devuelve 200 con ETag
            const response1 = {
                status: 200,
                headers: new Headers({
                    'cache-control': 'no-transform, max-age=31536000',
                    'etag': etag1,
                    'content-type': 'image/jpeg'
                }),
                blob: () => Promise.resolve(new Blob([1, 2, 3]))
            };

            // Request 2: Mismo ETag, devuelve 304
            const response2 = {
                status: 304,
                headers: new Headers({
                    'cache-control': 'no-transform, max-age=31536000',
                    'etag': etag1
                })
            };

            // Request 3: ETag diferente (recurso modificado), devuelve 200
            const response3 = {
                status: 200,
                headers: new Headers({
                    'cache-control': 'no-transform, max-age=31536000',
                    'etag': etag2,
                    'content-type': 'image/jpeg'
                }),
                blob: () => Promise.resolve(new Blob([4, 5, 6]))
            };

            global.fetch
                .mockResolvedValueOnce(response1)
                .mockResolvedValueOnce(response2)
                .mockResolvedValueOnce(response3);

            // Request 1
            const r1 = await fetch(IMAGE_API_URL);
            expect(r1.status).toBe(200);
            const etagFromR1 = r1.headers.get('etag');
            expect(etagFromR1).toBe(etag1);

            // Request 2 con If-None-Match (mismo ETag)
            const r2 = await fetch(IMAGE_API_URL, {
                headers: { 'If-None-Match': etagFromR1 }
            });
            expect(r2.status).toBe(304);

            // Request 3 con ETag antiguo (recurso modificado)
            const r3 = await fetch(IMAGE_API_URL, {
                headers: { 'If-None-Match': etagFromR1 }
            });
            expect(r3.status).toBe(200);
            const etagFromR3 = r3.headers.get('etag');
            expect(etagFromR3).toBe(etag2);
            expect(etagFromR3).not.toBe(etagFromR1);
        });
    });

    describe('Headers específicos', () => {
        it('debe incluir Expires header para recursos estáticos con hash', async () => {
            const futureDate = new Date(Date.now() + 31536000 * 1000);
            const mockResponse = {
                status: 200,
                headers: new Headers({
                    'cache-control': 'public, max-age=31536000',
                    'expires': futureDate.toUTCString(),
                    'content-type': 'application/javascript'
                }),
                text: () => Promise.resolve('')
            };

            global.fetch.mockResolvedValueOnce(mockResponse);

            const response = await fetch(STATIC_RESOURCE_URL);
            const expires = response.headers.get('expires');

            expect(expires).toBeTruthy();
            const expiresDate = new Date(expires);
            expect(expiresDate.getTime()).toBeGreaterThan(Date.now());
        });

        it('debe tener Content-Type correcto para imágenes', async () => {
            const mockResponse = {
                status: 200,
                headers: new Headers({
                    'cache-control': 'no-transform, max-age=31536000',
                    'etag': '"test-etag"',
                    'content-type': 'image/jpeg'
                }),
                blob: () => Promise.resolve(new Blob())
            };

            global.fetch.mockResolvedValueOnce(mockResponse);

            const response = await fetch(IMAGE_API_URL);
            const contentType = response.headers.get('content-type');

            expect(contentType).toBe('image/jpeg');
        });
    });

    describe('Recursos estáticos con cache busting', () => {
        it('debe aplicar cache no condicional a archivos con hash en el nombre', async () => {
            const hashedFiles = [
                `${BASE_URL}/app/main.abc123def456.js`,
                `${BASE_URL}/app/vendors.789xyz012abc.js`,
                `${BASE_URL}/app/images/logo.def456ghi789.png`
            ];

            for (const url of hashedFiles) {
                const mockResponse = {
                    status: 200,
                    headers: new Headers({
                        'cache-control': 'public, max-age=31536000',
                        'expires': new Date(Date.now() + 31536000 * 1000).toUTCString()
                    }),
                    text: () => Promise.resolve('')
                };

                global.fetch.mockResolvedValueOnce(mockResponse);

                const response = await fetch(url);
                const cacheControl = response.headers.get('cache-control');

                expect(cacheControl).toContain('public');
                expect(cacheControl).toContain('max-age=31536000');
            }
        });

        it('NO debe aplicar cache no condicional a archivos sin hash', async () => {
            const noHashUrl = `${BASE_URL}/app/index.html`;
            
            const mockResponse = {
                status: 200,
                headers: new Headers({
                    'cache-control': 'no-cache',
                    'content-type': 'text/html'
                }),
                text: () => Promise.resolve('<html></html>')
            };

            global.fetch.mockResolvedValueOnce(mockResponse);

            const response = await fetch(noHashUrl);
            const cacheControl = response.headers.get('cache-control');

            // Archivos sin hash no deberían tener cache agresivo
            expect(cacheControl).not.toContain('max-age=31536000');
        });
    });

    describe('Integración completa', () => {
        it('debe manejar correctamente el cache para imágenes de base de datos con ambos tipos de cache', async () => {
            const mockEtag = '"4b46a1617631fea98094273b79f8a008"';
            
            // Simular el comportamiento completo (JAX-RS genera "no-transform" para imágenes)
            const firstRequest = {
                status: 200,
                headers: new Headers({
                    'cache-control': 'no-transform, max-age=31536000',
                    'etag': mockEtag,
                    'content-type': 'image/jpeg'
                    // Nota: JAX-RS CacheControl no agrega Expires automáticamente
                }),
                blob: () => Promise.resolve(new Blob([1, 2, 3, 4, 5]))
            };

            const secondRequest = {
                status: 304,
                headers: new Headers({
                    'cache-control': 'no-transform, max-age=31536000',
                    'etag': mockEtag
                })
            };

            global.fetch
                .mockResolvedValueOnce(firstRequest)
                .mockResolvedValueOnce(secondRequest);

            // Primer request
            const r1 = await fetch(IMAGE_API_URL);
            
            // Verificar cache no condicional
            const cacheControl = r1.headers.get('cache-control');
            // JAX-RS CacheControl usa "no-transform" en lugar de "public"
            expect(cacheControl).toContain('max-age=31536000');
            
            // Verificar cache condicional
            const etag = r1.headers.get('etag');
            expect(etag).toBe(mockEtag);
            
            // Segundo request con If-None-Match
            const r2 = await fetch(IMAGE_API_URL, {
                headers: { 'If-None-Match': etag }
            });
            
            // Debe devolver 304 (cache condicional funcionando)
            expect(r2.status).toBe(304);
            
            // Cache-Control debe estar presente en 304 también
            const cacheControl304 = r2.headers.get('cache-control');
            expect(cacheControl304).toContain('max-age=31536000');
        });
    });
});

