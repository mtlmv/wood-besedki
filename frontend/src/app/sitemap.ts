import type {MetadataRoute} from 'next';
import {categories} from '@/lib/catalog';
import {loadProducts} from '@/lib/products-server';

const origin='https://wood-besedki.ru';

export default async function sitemap():Promise<MetadataRoute.Sitemap>{
 const products=await loadProducts();
 const populated=new Set(products.map(product=>product.category));
 return [
  {url:origin+'/'},
  {url:origin+'/catalog'},
  ...categories.filter(category=>populated.has(category.id)).map(category=>({url:`${origin}/catalog?category=${category.id}`})),
  ...products.map(product=>({url:`${origin}/catalog/${encodeURIComponent(product.id)}`})),
 ];
}
