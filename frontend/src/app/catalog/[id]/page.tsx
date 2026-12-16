import { notFound } from 'next/navigation';
import type {Metadata} from 'next';
import { loadProducts } from '@/lib/products-server';
import {formatPrice,priceUnit} from '@/lib/catalog';
import Configuration from './configuration';
import Gallery from './gallery';
import Recommendations from './recommendations';

export async function generateMetadata({params}:{params:Promise<{id:string}>}):Promise<Metadata>{
 const {id}=await params;
 const product=(await loadProducts()).find(value=>value.id===id);
 if(!product)return {title:'Товар не найден — Wood Besedki',robots:{index:false}};
 return {
  title:`${product.name} — Wood Besedki`,
  description:product.description??`${product.name} в каталоге Wood Besedki. Фотографии изделия и заявка на изготовление.`,
  alternates:{canonical:`/catalog/${product.id}`},
 };
}

export default async function ProductPage({ params }: { params: Promise<{ id: string }> }) {
  const { id } = await params;
  const allProducts = await loadProducts();
  const product = allProducts.find(p => p.id === id);
  if (!product) notFound();

  return (
    <main id="main" className="page product-detail">
      <Gallery name={product.name} images={product.images??[product.image]} productId={product.id}/>
      <div className="product-body">
        <h1>{product.name}</h1>
        {formatPrice(product)&&<p className="product-price">{formatPrice(product)}{priceUnit(product)&&<small> {priceUnit(product)}</small>}</p>}
        <Configuration key={product.id} product={product} />
      </div>
      <Recommendations current={product} all={allProducts}/>
    </main>
  );
}
