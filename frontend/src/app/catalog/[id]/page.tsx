import { notFound } from 'next/navigation';
import { products } from '@/lib/catalog';
import Configuration from './configuration';
import Gallery from './gallery';
import FavoriteButton from '@/components/favorite-button';

export default async function ProductPage({ params }: { params: Promise<{ id: string }> }) {
  const { id } = await params;
  const product = products.find(p => p.id === id);
  if (!product) notFound();

  return (
    <main id="main" className="page product-detail">
      <Gallery name={product.name} images={product.images??[product.image]}/>
      <div className="product-body">
        <h1>{product.name}</h1>
        <FavoriteButton productId={product.id}/>
        <p className="product-price">{product.price?`${product.price.toLocaleString('ru-RU')} ₽`:'Цена по запросу'}</p>
        <Configuration productId={product.id} />
        <p className="product-note">{product.defaults?'Цена указана для базовых параметров. Изменённую конфигурацию уточним при заказе.':'Детали и стоимость уточним при заказе.'}</p>
      </div>
    </main>
  );
}
