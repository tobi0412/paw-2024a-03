import { expect, afterEach, vi } from 'vitest';
import { cleanup } from '@testing-library/react';
import '@testing-library/jest-dom';

// Cleanup después de cada test para evitar memory leaks
afterEach(() => {
    cleanup();
});

// Mock de localStorage
const localStorageMock = (() => {
    let store = {};

    return {
        getItem: vi.fn((key) => store[key] || null),
        setItem: vi.fn((key, value) => {
            store[key] = value.toString();
        }),
        removeItem: vi.fn((key) => {
            delete store[key];
        }),
        clear: vi.fn(() => {
            store = {};
        }),
        get length() {
            return Object.keys(store).length;
        },
        key: vi.fn((index) => {
            const keys = Object.keys(store);
            return keys[index] || null;
        })
    };
})();

global.localStorage = localStorageMock;

// Mock de sessionStorage
const sessionStorageMock = (() => {
    let store = {};

    return {
        getItem: vi.fn((key) => store[key] || null),
        setItem: vi.fn((key, value) => {
            store[key] = value.toString();
        }),
        removeItem: vi.fn((key) => {
            delete store[key];
        }),
        clear: vi.fn(() => {
            store = {};
        }),
        get length() {
            return Object.keys(store).length;
        },
        key: vi.fn((index) => {
            const keys = Object.keys(store);
            return keys[index] || null;
        })
    };
})();

global.sessionStorage = sessionStorageMock;

// Mock básico de fetch (se puede sobrescribir en tests específicos)
global.fetch = vi.fn();

// Mock de console.error para tests más limpios (opcional)
// Descomentar si quieres silenciar errores esperados en tests
// const originalError = console.error;
// beforeAll(() => {
//   console.error = vi.fn();
// });
// afterAll(() => {
//   console.error = originalError;
// });

// Helper para resetear todos los mocks entre tests
export const resetAllMocks = () => {
    vi.clearAllMocks();
    localStorageMock.clear();
    sessionStorageMock.clear();
};
