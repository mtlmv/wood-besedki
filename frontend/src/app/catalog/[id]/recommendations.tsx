import Link from 'next/link';
import {formatPrice,priceUnit,type Product} from '@/lib/catalog';
import {relatedProducts} from '@/lib/recommendations';

function Card({product}:{product:Product}){
 return <Link href={`/catalog/${product.id}`} className="recommendation-card"><span className="recommendation-photo" style={{backgroundImage:`url("${product.image}")`,backgroundSize:'cover',backgroundPosition:'center'}}/><span className="recommendation-name">{product.name}</span>{formatPrice(product)&&<small>{formatPrice(product)}{priceUnit(product)&&<em> · {priceUnit(product)}</em>}</small>}</Link>;
}

export default function Recommendations({current,all}:{current:Product;all:Product[]}){
 const items=relatedProducts(current,all);
 if(!items.length)return null;
 return <section className="product-recommendations" aria-label="Другие товары">
  <h2>Вам может понравиться</h2>
  <div className="recommendation-grid">{items.slice(0,6).map(product=><Card key={product.id} product={product}/>)}</div>
  <h2>Посмотрите также</h2>
  <div className="recommendation-strip">{items.slice(3,14).map(product=><Card key={product.id} product={product}/>)}</div>
 </section>;
}
