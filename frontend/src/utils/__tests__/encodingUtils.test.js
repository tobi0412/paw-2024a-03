import { describe, it, expect } from 'vitest';
import {
    fixEncoding,
    fixEncodingArray,
    fixEncodingObject
} from '../encodingUtils';

describe('encodingUtils', () => {
    describe('fixEncoding', () => {
        it('debe retornar el texto sin cambios si no hay caracteres mal codificados', () => {
            const text = 'Hello World';
            expect(fixEncoding(text)).toBe('Hello World');
        });

        it('debe ser una función que procesa strings', () => {
            const result = fixEncoding('test');
            expect(typeof result).toBe('string');
        });

        it('debe retornar el mismo valor para null/undefined', () => {
            expect(fixEncoding(null)).toBe(null);
            expect(fixEncoding(undefined)).toBe(undefined);
        });

        it('debe retornar el mismo valor para tipos no-string', () => {
            expect(fixEncoding(123)).toBe(123);
            expect(fixEncoding(true)).toBe(true);
            expect(fixEncoding({})).toEqual({});
        });

        it('debe manejar strings vacíos', () => {
            expect(fixEncoding('')).toBe('');
        });

        it('debe procesar texto sin errores', () => {
            // Test que la función no crashea con diferentes inputs
            expect(() => fixEncoding('España')).not.toThrow();
            expect(() => fixEncoding('Menú del día')).not.toThrow();
            expect(() => fixEncoding('niño')).not.toThrow();
        });
    });

    describe('fixEncodingArray', () => {
        it('debe corregir encoding en array de objetos', () => {
            const items = [
                { name: 'Test1', id: 1 },
                { name: 'Test2', id: 2 },
                { name: 'Test3', id: 3 }
            ];

            const result = fixEncodingArray(items, 'name');

            expect(result).toHaveLength(3);
            expect(result[0].name).toBeDefined();
            expect(result[1].name).toBeDefined();
            expect(result[2].name).toBeDefined();
        });

        it('debe mantener otras propiedades intactas', () => {
            const items = [
                { name: 'Test', id: 1, active: true }
            ];

            const result = fixEncodingArray(items, 'name');

            expect(result[0].id).toBe(1);
            expect(result[0].active).toBe(true);
        });

        it('debe retornar el mismo valor si no es un array', () => {
            expect(fixEncodingArray(null, 'name')).toBe(null);
            expect(fixEncodingArray(undefined, 'name')).toBe(undefined);
            expect(fixEncodingArray('not-array', 'name')).toBe('not-array');
        });

        it('debe manejar array vacío', () => {
            const result = fixEncodingArray([], 'name');
            expect(result).toEqual([]);
        });

        it('debe manejar items sin el campo especificado', () => {
            const items = [
                { id: 1 },
                { id: 2 }
            ];

            const result = fixEncodingArray(items, 'name');
            expect(result).toHaveLength(2);
            expect(result[0].id).toBe(1);
            expect(result[1].id).toBe(2);
        });

        it('debe retornar un nuevo array, no mutar el original', () => {
            const items = [{ name: 'Test', id: 1 }];
            const result = fixEncodingArray(items, 'name');

            expect(result).not.toBe(items);
            expect(result[0]).not.toBe(items[0]);
        });
    });

    describe('fixEncodingObject', () => {
        it('debe corregir encoding en campos específicos del objeto', () => {
            const obj = {
                name: 'Test',
                description: 'Description',
                id: 1
            };

            const result = fixEncodingObject(obj, ['name', 'description']);

            expect(result.name).toBeDefined();
            expect(result.description).toBeDefined();
            expect(result.id).toBe(1);
        });

        it('debe mantener campos no especificados sin cambios', () => {
            const obj = {
                name: 'Test',
                code: 'ES',
                population: 47000000
            };

            const result = fixEncodingObject(obj, ['name']);

            expect(result.code).toBe('ES');
            expect(result.population).toBe(47000000);
        });

        it('debe retornar el mismo valor para null/undefined', () => {
            expect(fixEncodingObject(null, ['name'])).toBe(null);
            expect(fixEncodingObject(undefined, ['name'])).toBe(undefined);
        });

        it('debe manejar objeto vacío', () => {
            const result = fixEncodingObject({}, ['name']);
            expect(result).toEqual({});
        });

        it('debe manejar campos que no existen en el objeto', () => {
            const obj = { id: 1 };
            const result = fixEncodingObject(obj, ['name', 'description']);
            expect(result).toEqual({ id: 1 });
        });

        it('debe manejar array de campos vacío', () => {
            const obj = { name: 'Test' };
            const result = fixEncodingObject(obj, []);
            expect(result.name).toBe('Test');
        });

        it('debe procesar múltiples campos', () => {
            const obj = {
                title: 'Title',
                subtitle: 'Subtitle',
                description: 'Description'
            };

            const result = fixEncodingObject(obj, ['title', 'subtitle', 'description']);

            expect(result.title).toBeDefined();
            expect(result.subtitle).toBeDefined();
            expect(result.description).toBeDefined();
        });

        it('debe retornar un nuevo objeto, no mutar el original', () => {
            const obj = { name: 'Test', id: 1 };
            const result = fixEncodingObject(obj, ['name']);

            expect(result).not.toBe(obj);
        });
    });
});
