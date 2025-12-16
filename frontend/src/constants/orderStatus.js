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

