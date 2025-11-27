export const API_BASE =
  process.env.NODE_ENV === 'production'
    ? '/paw-2024a-03/api'
    : 'http://localhost:8081/api';

const normalizeBase = (base) => base.replace(/\/+$/, '');

export const getResourceUri = (resource) => {
  if (!resource) return null;
  if (typeof resource === 'string') return resource;
  if (resource.self) return resource.self;
  return null;
};

// Normalizar URI de plato: convertir /api/dish/ a /api/dishes/ para consistencia
export const normalizeDishUri = (uri) => {
  if (!uri) return null;
  if (typeof uri === 'string') {
    return uri.replace(/\/api\/dish\//i, '/api/dishes/');
  }
  return uri;
};

export const extractIdFromUri = (uri, resourceSegment) => {
  const resourceUri = getResourceUri(uri);
  if (!resourceUri || !resourceSegment) return null;
  // Normalizar: convertir /api/dish/ a /api/dishes/ para compatibilidad
  const normalizedUri = resourceUri.replace(/\/api\/dish\//i, '/api/dishes/');
  const regex = new RegExp(`${resourceSegment}/(\\d+)`, 'i');
  const match = normalizedUri.match(regex);
  return match ? match[1] : null;
};

export const toApiPath = (uri) => {
  const resourceUri = getResourceUri(uri);
  if (!resourceUri) return null;
  // Normalizar: convertir /api/dish/ a /api/dishes/ para compatibilidad
  const normalizedUri = resourceUri.replace(/\/api\/dish\//i, '/api/dishes/');
  const normalizedBase = normalizeBase(API_BASE);
  if (normalizedUri.startsWith(normalizedBase)) {
    return normalizedUri.substring(normalizedBase.length);
  }
  return normalizedUri;
};

export const areSameResource = (a, b) => {
  const uriA = getResourceUri(a);
  const uriB = getResourceUri(b);
  if (!uriA || !uriB) return false;
  return uriA.replace(/\/+$/, '') === uriB.replace(/\/+$/, '');
};

export const getOrderNumber = (order) =>
  extractIdFromUri(getResourceUri(order), 'orders');

export const getDishIdFromUri = (dish) =>
  extractIdFromUri(getResourceUri(dish), 'dishes');

export const getChefIdFromUri = (chef) =>
  extractIdFromUri(getResourceUri(chef), 'chefs');

export const getUserIdFromUri = (user) =>
  extractIdFromUri(getResourceUri(user), 'users');

export const resolveResourceId = (resource, segment) => {
  if (resource === null || resource === undefined) return null;
  if (typeof resource === 'number') return resource;
  if (typeof resource === 'string') {
    const parsed = parseInt(resource, 10);
    if (!Number.isNaN(parsed)) {
      return parsed;
    }
  }
  if (typeof resource === 'object' && typeof resource.id === 'number') {
    return resource.id;
  }
  const uri = getResourceUri(resource);
  const extracted = extractIdFromUri(uri, segment);
  return extracted ? parseInt(extracted, 10) : null;
};

export const resolveDishId = (dishRef) => resolveResourceId(dishRef, 'dishes');

export const resolveChefId = (chefRef) => resolveResourceId(chefRef, 'chefs');

export const resolveUserId = (userRef) => resolveResourceId(userRef, 'users');

export const getCategoryIdFromEntity = (category) =>
  resolveResourceId(category, 'categories');

export const getNeighborhoodIdFromEntity = (neighborhood) =>
  resolveResourceId(neighborhood, 'neighborhoods');

export const resolveNeighborhoodId = (neighborhoodRef) =>
  resolveResourceId(neighborhoodRef, 'neighborhoods');

export const getResourceKey = (resource, fallback = '') => {
  const uri = getResourceUri(resource);
  if (uri) return uri;
  if (typeof resource === 'object' && resource !== null) {
    if (resource.name) return resource.name;
    if (resource.title) return resource.title;
  }
  if (typeof resource === 'string') return resource;
  if (fallback) return fallback;
  return `resource-${Math.random().toString(36).slice(2)}`;
};

const buildResourceUri = (segment, id) => `${API_BASE.replace(/\/+$/, '')}/${segment}/${id}`;

const ensureResourceUri = (resource, segment) => {
  const uri = getResourceUri(resource);
  if (uri) return uri;
  const id = resolveResourceId(resource, segment);
  return id !== null && id !== undefined ? buildResourceUri(segment, id) : null;
};

export const ensureChefUri = (chefRef) => ensureResourceUri(chefRef, 'chefs');

export const ensureDishUri = (dishRef) => ensureResourceUri(dishRef, 'dishes');

export const ensureUserUri = (userRef) => ensureResourceUri(userRef, 'users');

export const ensureNeighborhoodUri = (neighborhoodRef) =>
  ensureResourceUri(neighborhoodRef, 'neighborhoods');

