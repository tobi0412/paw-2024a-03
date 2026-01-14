/**
 * Constantes para filtros de estado de órdenes.
 * Estos valores corresponden EXACTAMENTE a los códigos del enum OrderStatus en el backend.
 * 
 * IMPORTANTE: Estos valores deben coincidir con los códigos definidos en
 * OrderStatus.java:
 * - PENDING_CONFIRMATION = 1
 * - REJECTED = 2
 * - PENDING_PAYMENT = 3
 * - PAYMENT_MADE = 4
 * - READY_FOR_PICKUP = 5
 * - DELIVERED = 6
 */
export const ORDER_STATUS_FILTER = {
  /** Mostrar todas las órdenes */
  ALL: 0,
  /** Pendiente de confirmación (código 1) */
  PENDING_CONFIRMATION: 1,
  /** Rechazado (código 2) */
  REJECTED: 2,
  /** Pendiente de pago (código 3) */
  PENDING_PAYMENT: 3,
  /** Pago realizado / En preparación (código 4) */
  PAYMENT_MADE: 4,
  /** Listo para retirar (código 5) */
  READY_FOR_PICKUP: 5,
  /** Entregado (código 6) */
  DELIVERED: 6
};

/**
 * Mapeo de códigos de estado a nombres legibles (para debugging)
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

