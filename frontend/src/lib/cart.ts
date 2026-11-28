export const CART_KEY = 'wood-besedki.cart.v1';
export type CartItem = { productId: string; material: string; length: number | null; width: number | null; height: number | null; quantity: number };
export function parseCart(raw: string | null): CartItem[] {
 try {
  const data: unknown = JSON.parse(raw ?? '[]');
  if (!Array.isArray(data)) return [];
  return data.filter((item): item is CartItem => {
   if (!item || typeof item !== 'object') return false;
   return typeof item.productId === 'string' && item.productId.length > 0 && typeof item.material === 'string' &&
    ['length','width','height'].every(k => (item[k] === null || (typeof item[k] === 'number' && Number.isFinite(item[k]) && item[k] > 0))) &&
    Number.isInteger(item.quantity) && item.quantity > 0 && item.quantity <= 99;
  });
 } catch { return []; }
}
