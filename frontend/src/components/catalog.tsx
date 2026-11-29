"use client";
import Link from 'next/link';
import {useEffect,useState} from 'react';
import {categories,categoryImage,products,type Product} from '@/lib/catalog';
import FavoriteButton from './favorite-button';

export function ProductCard({product}:{product:Product}){
 return <article className="product-card"><Link href={'/catalog/'+product.id}><img src={product.image} alt={product.name} width="300" height="320"/><h3>{product.name}</h3></Link><FavoriteButton productId={product.id}/></article>;
}

export default function Catalog({selected,search,initialQuery=''}:{selected?:string;search?:boolean;initialQuery?:string}){
 const [query,setQuery]=useState(initialQuery);
 useEffect(()=>setQuery(initialQuery),[initialQuery]);
 const category=categories.find(c=>c.id===selected);
 const visible=products.filter(p=>(!category||p.category===category.id)&&p.name.toLocaleLowerCase('ru').includes(query.toLocaleLowerCase('ru')));
 return <main id="main" className="page catalog">{category&&<h1>{category.name}</h1>}<label className="catalog-search"><span className="sr-only">Поиск по каталогу</span><input autoFocus={search} type="search" value={query} onChange={e=>setQuery(e.target.value)} placeholder="Поиск по каталогу"/></label>{!category&&!query&&<nav className="catalog-categories" aria-label="Категории товаров">{categories.map(c=><Link key={c.id} href={'/catalog?category='+c.id}><img src={categoryImage(c.id)} alt="" loading="lazy"/><span>{c.name}</span></Link>)}</nav>}{!query&&visible.length>0&&<section className="catalog-featured" aria-label="Подборка товаров"><h2>Посмотрите также</h2><div className="catalog-featured-track">{visible.slice(0,6).map(p=><Link href={'/catalog/'+p.id} key={p.id}><img src={p.image} alt="" loading="lazy"/><span>{p.name}</span></Link>)}</div></section>}{visible.length>0&&<section className="catalog-list" aria-label="Все товары"><h2>{category?`Все товары: ${category.name.toLowerCase()}`:'Все товары'}</h2><div className="product-grid">{visible.map(p=><ProductCard product={p} key={p.id}/>)}</div></section>}{!visible.length&&<p className="empty">Изделия не найдены.</p>}</main>;
}
