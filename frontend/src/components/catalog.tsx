"use client";
import Link from 'next/link';
import {useEffect,useState} from 'react';
import {categories,products,type Product} from '@/lib/catalog';
import FavoriteButton from './favorite-button';

export function ProductCard({product}:{product:Product}){
 return <article className="product-card"><Link href={'/catalog/'+product.id}><img src={product.image} alt={product.name} width="300" height="320"/><h3>{product.name}</h3></Link><FavoriteButton productId={product.id}/>{product.price!==null&&<p className="card-price">{product.price.toLocaleString('ru-RU')} ₽</p>}</article>;
}

export default function Catalog({selected,search,initialQuery=''}:{selected?:string;search?:boolean;initialQuery?:string}){
 const [query,setQuery]=useState(initialQuery);
 useEffect(()=>setQuery(initialQuery),[initialQuery]);
 const category=categories.find(c=>c.id===selected);
 const visible=products.filter(p=>(!category||p.category===category.id)&&p.name.toLocaleLowerCase('ru').includes(query.toLocaleLowerCase('ru')));
 return <main id="main" className="page catalog">{category&&<h1>{category.name}</h1>}<label className="catalog-search"><span className="sr-only">Поиск по каталогу</span><input autoFocus={search} type="search" value={query} onChange={e=>setQuery(e.target.value)} placeholder="Поиск по каталогу"/></label>{!category&&!query?<nav className="catalog-categories" aria-label="Категории товаров">{categories.map(c=><Link key={c.id} href={'/catalog?category='+c.id}>{c.name}</Link>)}</nav>:<><div className="product-grid">{visible.map(p=><ProductCard product={p} key={p.id}/>)}</div>{!visible.length&&<p className="empty">{query?'Изделия не найдены.':'Товары этой категории появятся после наполнения каталога.'}</p>}</>}</main>;
}
