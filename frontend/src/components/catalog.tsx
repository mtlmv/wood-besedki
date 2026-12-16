"use client";
import Link from 'next/link';
import {useEffect,useState} from 'react';
import {categories,categoryImage,formatPrice,priceUnit,type Product} from '@/lib/catalog';
import FavoriteButton from './favorite-button';

export function ProductCard({product}:{product:Product}){
 return <article className="product-card"><Link href={'/catalog/'+product.id}><span className="card-image"><img src={product.image} alt={product.name} width="300" height="320"/></span><h3>{product.name}</h3>{formatPrice(product)&&<p className="card-price"><strong>{formatPrice(product)}</strong>{priceUnit(product)&&<small>{priceUnit(product)}</small>}</p>}</Link><FavoriteButton productId={product.id}/></article>;
}

export default function Catalog({products,selected,search,initialQuery=''}:{products:Product[];selected?:string;search?:boolean;initialQuery?:string}){
 const [query,setQuery]=useState(initialQuery);
 useEffect(()=>setQuery(initialQuery),[initialQuery]);
 const category=categories.find(c=>c.id===selected);
 const visible=products.filter(p=>(!category||p.category===category.id)&&p.name.toLocaleLowerCase('ru').includes(query.toLocaleLowerCase('ru')));
 return <main id="main" className="page catalog">{category&&<h1>{category.name}</h1>}<label className="catalog-search"><span className="sr-only">Поиск по каталогу</span><input autoFocus={search} type="search" value={query} onChange={e=>setQuery(e.target.value)} placeholder="Поиск по каталогу"/></label>{!category&&!query&&<nav className="catalog-categories" aria-label="Категории товаров">{categories.map(c=><Link key={c.id} href={'/catalog?category='+c.id} style={{display:"flex",flexDirection:"column",alignItems:"stretch",justifyContent:"flex-start",height:"auto",minHeight:0,padding:0}}><img className="category-photo" style={{display:"block",position:"relative",inset:"auto",zIndex:0,width:"100%",height:"auto",aspectRatio:"1 / 1",objectFit:"cover",flex:"none",opacity:1,filter:"none",transform:"none"}} src={categoryImage(c.id,products)} alt="" loading="lazy"/><span>{c.name}</span></Link>)}</nav>}{!query&&visible.length>0&&<section className="catalog-featured" aria-label="Подборка товаров"><h2>Посмотрите также</h2><div className="catalog-featured-track">{visible.slice(0,6).map(p=><Link href={'/catalog/'+p.id} key={p.id}><img src={p.image} alt="" loading="lazy"/><span>{p.name}</span>{formatPrice(p)&&<strong>{formatPrice(p)}{priceUnit(p)&&<small> {priceUnit(p)}</small>}</strong>}</Link>)}</div></section>}{visible.length>0&&<section className="catalog-list" aria-label="Все товары"><h2>{category?`Все товары: ${category.name.toLowerCase()}`:'Все товары'}</h2><div className="product-grid">{visible.map(p=><ProductCard product={p} key={p.id}/>)}</div></section>}{!visible.length&&<p className="empty">Изделия не найдены.</p>}</main>;
}
