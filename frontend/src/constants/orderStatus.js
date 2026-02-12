/**
 * Constantes para filtros de estado de órdenes.
 * Estos valores corresponden a los nombres del enum OrderStatus en el backend.
 */
export const ORDER_STATUS_FILTER = {
  /** Mostrar todas las órdenes */
  ALL: '',
  /** Pendiente de confirmación */
  PENDING_CONFIRMATION: 'PENDING_CONFIRMATION',
  /** Rechazado */
  REJECTED: 'REJECTED',
  /** Pendiente de pago */
  PENDING_PAYMENT: 'PENDING_PAYMENT',
  /** Pago realizado / En preparación */
  PAYMENT_MADE: 'PAYMENT_MADE',
  /** Listo para retirar */
  READY_FOR_PICKUP: 'READY_FOR_PICKUP',
  /** Entregado */
  DELIVERED: 'DELIVERED'
};

/**
 * Mapeo de estados a nombres legibles (para debugging)
 */
export const ORDER_STATUS_NAMES = {
  [ORDER_STATUS_FILTER.ALL]: 'ALL',
  [ORDER_STATUS_FILTER.PENDING_CONFIRMATION]: 'PENDING_CONFIRMATION',
  [ORDER_STATUS_FILTER.REJECTED]: 'REJECTED',
  [ORDER_STATUS_FILTER.PENDING_PAYMENT]: 'PENDING_PAYMENT',
  [ORDER_STATUS_FILTER.PAYMENT_MADE]: 'PAYMENT_MADE',
  [ORDER_STATUS_FILTER.READY_FOR_PICKUP]: 'READY_FOR_PICKUP',
  [ORDER_STATUS_FILTER.DELIVERED]: 'DELIVERED'
};

/**
 * Array con todos los valores válidos de OrderStatus (nombres del enum).
 * Útil para validaciones y comparaciones en lugar de usar magic strings.
 * 
 * IMPORTANTE: Estos valores deben coincidir con los nombres del enum OrderStatus.java:
 * PENDING_CONFIRMATION, REJECTED, PENDING_PAYMENT, PAYMENT_MADE, READY_FOR_PICKUP, DELIVERED
 */
export const ORDER_STATUS_VALUES = [
  'PENDING_CONFIRMATION',
  'REJECTED',
  'PENDING_PAYMENT',
  'PAYMENT_MADE',
  'READY_FOR_PICKUP',
  'DELIVERED'
];

/**
 * Constantes individuales para cada valor de OrderStatus.
 * Útil para comparaciones y llamadas a funciones sin usar magic strings.
 */
export const ORDER_STATUS = {
  PENDING_CONFIRMATION: 'PENDING_CONFIRMATION',
  REJECTED: 'REJECTED',
  PENDING_PAYMENT: 'PENDING_PAYMENT',
  PAYMENT_MADE: 'PAYMENT_MADE',
  READY_FOR_PICKUP: 'READY_FOR_PICKUP',
  DELIVERED: 'DELIVERED'
};

/**
 * Regex pattern para validación de OrderStatus.
 * Generado desde ORDER_STATUS_VALUES para evitar magic strings.
 */
export const ORDER_STATUS_PATTERN = new RegExp(
  `^(${ORDER_STATUS_VALUES.join('|')})$`
);

/**
 * Verifica si un string es un valor válido de OrderStatus.
 * 
 * @param {string} status - El string a validar
 * @returns {boolean} true si es un valor válido, false en caso contrario
 */
export const isValidOrderStatus = (status) => {
  return ORDER_STATUS_VALUES.includes(status);
};

