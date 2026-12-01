import 'server-only';
import {withCurrentImages,type Product} from './catalog';

export async function loadProducts():Promise<Product[]> {
 try {
  const response=await fetch(`${process.env.BACKEND_URL??'http://127.0.0.1:8080'}/api/products`,{cache:'no-store'});
  if(!response.ok)throw new Error(`Catalog HTTP ${response.status}`);
  return (await response.json() as Product[]).map(withCurrentImages);
 }catch{return []}
}
