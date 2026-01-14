/**
 * Constantes para Steps (etapas del menú).
 * Estos valores corresponden EXACTAMENTE a los valores del enum Step en el backend.
 * 
 * IMPORTANTE: Estos valores deben coincidir con el enum Step.java:
 * - ENTRADA = código 1, nombre "Entrada", clave "entrada"
 * - PRINCIPAL = código 2, nombre "Plato principal", clave "principal"
 * - POSTRE = código 3, nombre "Postre", clave "postre"
 */

/**
 * Constantes individuales para cada valor de Step.
 * Contiene código, nombre del enum, nombre en español y clave en minúsculas.
 */
export const STEP = {
  ENTRADA: {
    code: 1,
    enumName: 'ENTRADA',
    name: 'Entrada',
    key: 'entrada'
  },
  PRINCIPAL: {
    code: 2,
    enumName: 'PRINCIPAL',
    name: 'Plato principal',
    key: 'principal'
  },
  POSTRE: {
    code: 3,
    enumName: 'POSTRE',
    name: 'Postre',
    key: 'postre'
  }
};

/**
 * Array con todos los valores de Step.
 */
export const STEP_VALUES = [
  STEP.ENTRADA,
  STEP.PRINCIPAL,
  STEP.POSTRE
];

/**
 * Mapeo de códigos a objetos Step.
 */
export const STEP_BY_CODE = {
  1: STEP.ENTRADA,
  2: STEP.PRINCIPAL,
  3: STEP.POSTRE
};

/**
 * Mapeo de claves (minúsculas) a objetos Step.
 */
export const STEP_BY_KEY = {
  entrada: STEP.ENTRADA,
  principal: STEP.PRINCIPAL,
  postre: STEP.POSTRE
};

/**
 * Mapeo de nombres en español a objetos Step.
 */
export const STEP_BY_NAME = {
  'Entrada': STEP.ENTRADA,
  'Plato principal': STEP.PRINCIPAL,
  'Postre': STEP.POSTRE
};

/**
 * Mapeo de códigos a claves (minúsculas) - para compatibilidad con código existente.
 */
export const STEP_CODE_TO_KEY = {
  1: STEP.ENTRADA.key,
  2: STEP.PRINCIPAL.key,
  3: STEP.POSTRE.key
};

/**
 * Mapeo de claves (minúsculas) a códigos - para compatibilidad con código existente.
 */
export const STEP_KEY_TO_CODE = {
  entrada: STEP.ENTRADA.code,
  principal: STEP.PRINCIPAL.code,
  postre: STEP.POSTRE.code
};

/**
 * Mapeo de nombres en español a códigos - para compatibilidad con código existente.
 */
export const STEP_NAME_TO_CODE = {
  'Entrada': STEP.ENTRADA.code,
  'Plato principal': STEP.PRINCIPAL.code,
  'Postre': STEP.POSTRE.code
};

/**
 * Mapeo de códigos a nombres en español - para compatibilidad con código existente.
 */
export const STEP_CODE_TO_NAME = {
  1: STEP.ENTRADA.name,
  2: STEP.PRINCIPAL.name,
  3: STEP.POSTRE.name
};

/**
 * Verifica si un código es un valor válido de Step.
 * 
 * @param {number|string} code - El código a validar
 * @returns {boolean} true si es un valor válido, false en caso contrario
 */
export const isValidStepCode = (code) => {
  const codeNum = typeof code === 'string' ? parseInt(code, 10) : code;
  return codeNum in STEP_BY_CODE;
};

/**
 * Verifica si una clave (minúsculas) es un valor válido de Step.
 * 
 * @param {string} key - La clave a validar
 * @returns {boolean} true si es un valor válido, false en caso contrario
 */
export const isValidStepKey = (key) => {
  return key && typeof key === 'string' && key.toLowerCase() in STEP_BY_KEY;
};

/**
 * Obtiene el objeto Step por código.
 * 
 * @param {number|string} code - El código del step
 * @returns {object|null} El objeto Step o null si no es válido
 */
export const getStepByCode = (code) => {
  const codeNum = typeof code === 'string' ? parseInt(code, 10) : code;
  return STEP_BY_CODE[codeNum] || null;
};

/**
 * Obtiene el objeto Step por clave (minúsculas).
 * 
 * @param {string} key - La clave del step
 * @returns {object|null} El objeto Step o null si no es válido
 */
export const getStepByKey = (key) => {
  if (!key || typeof key !== 'string') return null;
  return STEP_BY_KEY[key.toLowerCase()] || null;
};

