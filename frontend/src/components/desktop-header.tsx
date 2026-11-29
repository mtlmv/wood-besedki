"use client";
import Link from 'next/link';
import {useEffect,useState} from 'react';
import {usePathname} from 'next/navigation';
import {categories,products} from '@/lib/catalog';
import {useCart} from './store';
import BrandMark from './brand-mark';

export default function DesktopHeader(){
 const [open,setOpen]=useState(false);
 const pathname=usePathname();
 const {items}=useCart();
 useEffect(()=>setOpen(false),[pathname]);
 useEffect(()=>{if(!open)return;function escape(e:KeyboardEvent){if(e.key==='Escape')setOpen(false)}window.addEventListener('keydown',escape);return()=>window.removeEventListener('keydown',escape)},[open]);
 const count=items.reduce((n,item)=>n+item.quantity,0);
 return <>
  <header className="desktop-header"><div className="desktop-header-main">
   <Link className="desktop-brand-link" href="/" aria-label="Wood Besedki — главная"><BrandMark/></Link>
   <button type="button" className="desktop-catalog-trigger" aria-expanded={open} aria-controls="desktop-catalog-menu" onClick={()=>setOpen(v=>!v)}><svg viewBox="0 0 24 24" width="20" height="20" fill="currentColor" aria-hidden="true"><rect x="2" y="2" width="8" height="8" rx="2"/><rect x="14" y="2" width="8" height="8" rx="2"/><rect x="2" y="14" width="8" height="8" rx="2"/><rect x="14" y="14" width="8" height="8" rx="2"/></svg>Каталог</button>
   <form className="desktop-search" action="/catalog" method="get"><input type="search" name="q" aria-label="Поиск по каталогу" placeholder="Поиск по каталогу"/><button type="submit">Найти</button></form>
   <nav className="desktop-actions" aria-label="Разделы сайта"><Link href="/favorites">Избранное</Link><Link href="/cart">Корзина{count>0?` (${count})`:''}</Link></nav>
   <div className="desktop-social"><a href="https://t.me/+79674055548" target="_blank" rel="noopener noreferrer" aria-label="Написать в Telegram">TG</a><a href="https://wa.me/79674055548" target="_blank" rel="noopener noreferrer" aria-label="Написать в WhatsApp">WA</a></div>
  </div></header>
  {open&&<><button type="button" className="desktop-menu-backdrop" aria-label="Закрыть каталог" onClick={()=>setOpen(false)}/><nav className="desktop-catalog-menu desktop-category-list" id="desktop-catalog-menu" aria-label="Категории каталога">{categories.map(category=><details key={category.id}><summary>{category.name}<span aria-hidden="true">⌄</span></summary><div className="desktop-category-products"><Link href={'/catalog?category='+category.id} onClick={()=>setOpen(false)}>Все товары</Link>{products.filter(product=>product.category===category.id).map(product=><Link key={product.id} href={'/catalog/'+product.id} onClick={()=>setOpen(false)}>{product.name}</Link>)}</div></details>)}</nav></>}
 </>;
}
