import { notFound } from 'next/navigation';
import { loadProducts } from '@/lib/products-server';
import {formatPrice,priceUnit} from '@/lib/catalog';
import Configuration from './configuration';
import Gallery from './gallery';
import FavoriteButton from '@/components/favorite-button';

export default async function ProductPage({ params }: { params: Promise<{ id: string }> }) {
  const { id } = await params;
  const product = (await loadProducts()).find(p => p.id === id);
  if (!product) notFound();

  return (
    <main id="main" className="page product-detail">
      <Gallery name={product.name} images={product.images??[product.image]}/>
      <div className="product-body">
        <h1>{product.name}</h1>
        {formatPrice(product)&&<p className="product-price">{formatPrice(product)}{priceUnit(product)&&<small> {priceUnit(product)}</small>}</p>}
        <FavoriteButton productId={product.id}/>
        <Configuration product={product} />
      </div>
    </main>
  );
}
