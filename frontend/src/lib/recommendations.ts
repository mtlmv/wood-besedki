import type {Product} from './catalog';

function score(value:string){
 let hash=2166136261;
 for(const char of value)hash=Math.imul(hash^char.charCodeAt(0),16777619);
 return hash>>>0;
}

export function relatedProducts(current:Product,all:Product[]):Product[]{
 return all.filter(product=>product.id!==current.id)
  .sort((a,b)=>Number(b.category===current.category)-Number(a.category===current.category)
   ||score(current.id+a.id)-score(current.id+b.id))
  .slice(0,14);
}
