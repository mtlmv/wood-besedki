"use client";
import Link from 'next/link';
import {useCart} from '@/components/store';
import {products} from '@/lib/catalog';
import {ProductCard} from '@/components/catalog';
export default function Favorites(){
 const {favoriteIds,ready}=useCart();
 const saved=products.filter(p=>favoriteIds.includes(p.id));
 return <main id="main" className="page favorites"><h1>Избранное</h1>{!ready?<p role="status">Загрузка…</p>:saved.length?<div className="product-grid">{saved.map(p=><ProductCard key={p.id} product={p}/>)}</div>:<div className="empty-state"><div className="empty-state-icon" aria-hidden="true">♡</div><h2>Пока пусто</h2><p>Сохраняйте понравившиеся изделия, чтобы вернуться к ним позже.</p><Link className="button" href="/catalog">Перейти в каталог</Link></div>}</main>;
}
