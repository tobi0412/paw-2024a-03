import { describe, it, expect, vi } from 'vitest';
import { translateCategory } from '../categoryUtils';

describe('categoryUtils', () => {
    describe('translateCategory', () => {
        it('debe traducir categoría usando función t', () => {
            const mockT = vi.fn((key) => {
                const translations = {
                    'categories.ITALIAN': 'Italiana',
                    'categories.MEXICAN': 'Mexicana',
                    'categories.CHINESE': 'China'
                };
                return translations[key] || key;
            });

            expect(translateCategory('ITALIAN', mockT)).toBe('Italiana');
            expect(translateCategory('MEXICAN', mockT)).toBe('Mexicana');
            expect(translateCategory('CHINESE', mockT)).toBe('China');
        });

        it('debe retornar el nombre original si no hay traducción', () => {
            const mockT = vi.fn((key) => key); // Retorna la key sin traducir

            const result = translateCategory('UNKNOWN_CATEGORY', mockT);
            expect(result).toBe('UNKNOWN_CATEGORY');
        });

        it('debe retornar string vacío para valores null/undefined', () => {
            const mockT = vi.fn();

            expect(translateCategory(null, mockT)).toBe('');
            expect(translateCategory(undefined, mockT)).toBe('');
            expect(mockT).not.toHaveBeenCalled();
        });

        it('debe retornar string vacío para string vacío', () => {
            const mockT = vi.fn();

            expect(translateCategory('', mockT)).toBe('');
            expect(mockT).not.toHaveBeenCalled();
        });

        it('debe construir la key correctamente', () => {
            const mockT = vi.fn((key) => key);

            translateCategory('PIZZA', mockT);

            expect(mockT).toHaveBeenCalledWith('categories.PIZZA');
        });

        it('debe manejar categorías con espacios o caracteres especiales', () => {
            const mockT = vi.fn((key) => {
                if (key === 'categories.FAST_FOOD') return 'Comida Rápida';
                return key;
            });

            expect(translateCategory('FAST_FOOD', mockT)).toBe('Comida Rápida');
        });

        it('debe llamar a la función t exactamente una vez', () => {
            const mockT = vi.fn((key) => 'Traducción');

            translateCategory('CATEGORY', mockT);

            expect(mockT).toHaveBeenCalledTimes(1);
        });

        it('debe manejar categorías en minúsculas', () => {
            const mockT = vi.fn((key) => {
                if (key === 'categories.italian') return 'Italiana';
                return key;
            });

            expect(translateCategory('italian', mockT)).toBe('Italiana');
        });
    });
});
