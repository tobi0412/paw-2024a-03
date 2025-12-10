// Cache utility for storing fetched data and avoiding duplicate requests
class DataCache {
    constructor(ttl = 5 * 60 * 1000) { // 5 minutes default TTL
        this.cache = new Map();
        this.pending = new Map();
        this.ttl = ttl;
    }

    // Get cached data or undefined if not cached/expired
    get(key) {
        const cached = this.cache.get(key);
        if (!cached) return undefined;

        const now = Date.now();
        if (now - cached.timestamp > this.ttl) {
            this.cache.delete(key);
            return undefined;
        }

        return cached.data;
    }

    // Set data in cache
    set(key, data) {
        this.cache.set(key, {
            data,
            timestamp: Date.now()
        });
    }

    // Check if a request is pending
    isPending(key) {
        return this.pending.has(key);
    }

    // Get pending promise
    getPending(key) {
        return this.pending.get(key);
    }

    // Set pending promise
    setPending(key, promise) {
        this.pending.set(key, promise);
        // Clean up when promise resolves/rejects
        promise.finally(() => {
            this.pending.delete(key);
        });
    }

    // Clear all cache
    clear() {
        this.cache.clear();
        this.pending.clear();
    }

    // Clear specific key
    delete(key) {
        this.cache.delete(key);
        this.pending.delete(key);
    }
}

// Create singleton instances
export const chefCache = new DataCache();
export const dishCache = new DataCache();

// Batch fetcher utility
export class BatchFetcher {
    constructor(fetchFn, delay = 50) {
        this.fetchFn = fetchFn;
        this.delay = delay;
        this.queue = new Set();
        this.timer = null;
        this.promises = new Map();
    }

    // Add item to batch queue
    fetch(id) {
        // Return existing promise if already queued
        if (this.promises.has(id)) {
            return this.promises.get(id);
        }

        // Create new promise
        const promise = new Promise((resolve, reject) => {
            this.queue.add({ id, resolve, reject });

            // Clear existing timer
            if (this.timer) {
                clearTimeout(this.timer);
            }

            // Set new timer to batch requests
            this.timer = setTimeout(() => {
                this.flush();
            }, this.delay);
        });

        this.promises.set(id, promise);
        return promise;
    }

    // Flush the queue and execute batch fetch
    async flush() {
        if (this.queue.size === 0) return;

        const batch = Array.from(this.queue);
        this.queue.clear();
        this.timer = null;

        const ids = batch.map(item => item.id);

        try {
            // Execute batch fetch
            const results = await this.fetchFn(ids);

            // Resolve individual promises
            batch.forEach(({ id, resolve, reject }) => {
                const result = results.find(r => r.id === id || r.self?.includes(`/${id}`));
                if (result) {
                    resolve(result);
                } else {
                    reject(new Error(`Item ${id} not found in batch response`));
                }
                this.promises.delete(id);
            });
        } catch (error) {
            // Reject all promises on error
            batch.forEach(({ id, reject }) => {
                reject(error);
                this.promises.delete(id);
            });
        }
    }
}

// Helper to deduplicate and cache requests
export const cachedFetch = async (cache, key, fetchFn) => {
    // Check cache first
    const cached = cache.get(key);
    if (cached !== undefined) {
        return cached;
    }

    // Check if request is already pending
    if (cache.isPending(key)) {
        return cache.getPending(key);
    }

    // Create new request
    const promise = fetchFn().then(data => {
        cache.set(key, data);
        return data;
    });

    cache.setPending(key, promise);
    return promise;
};
