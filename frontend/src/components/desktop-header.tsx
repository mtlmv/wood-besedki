"use client";
import Link from 'next/link';
import {useEffect,useState} from 'react';
import {usePathname} from 'next/navigation';
import {categories,products} from '@/lib/catalog';
import {useCart} from './store';

export default function DesktopHeader(){
 const [open,setOpen]=useState(false);
 const [active,setActive]=useState<string>(categories[0].id);
 const pathname=usePathname();
 const {items}=useCart();
 useEffect(()=>setOpen(false),[pathname]);
 useEffect(()=>{if(!open)return;function escape(e:KeyboardEvent){if(e.key==='Escape')setOpen(false)}window.addEventListener('keydown',escape);return()=>window.removeEventListener('keydown',escape)},[open]);
 const chosen=categories.find(c=>c.id===active)!;
 const shown=products.filter(p=>p.category===chosen.id);
 const count=items.reduce((n,item)=>n+item.quantity,0);
 return <><header className="desktop-header"><div className="desktop-header-main"><Link className="desktop-brand" href="/">WOOD<span>BESEDKI</span></Link><button type="button" className="desktop-catalog-trigger" aria-expanded={open} aria-controls="desktop-catalog-menu" onClick={()=>setOpen(v=>!v)}><svg viewBox="0 0 24 24" width="20" height="20" fill="currentColor" aria-hidden="true"><rect x="2" y="2" width="8" height="8" rx="2"/><rect x="14" y="2" width="8" height="8" rx="2"/><rect x="2" y="14" width="8" height="8" rx="2"/><rect x="14" y="14" width="8" height="8" rx="2"/></svg>Каталог</button><form className="desktop-search" action="/catalog" method="get"><input type="search" name="q" aria-label="Поиск по каталогу" placeholder="Поиск по каталогу"/><button type="submit">Найти</button></form><nav className="desktop-actions" aria-label="Разделы сайта"><Link href="/profile">Профиль</Link><Link href="/favorites">Избранное</Link><Link href="/cart">Корзина{count>0?` (${count})`:''}</Link></nav><div className="desktop-social"><button type="button" disabled title="Telegram: ссылка появится позже">TG</button><a href="https://wa.me/79674055548" target="_blank" rel="noopener noreferrer" aria-label="Написать в WhatsApp">WA</a></div></div><div className="desktop-header-secondary"><span>Мебель и беседки из дерева</span><a className="desktop-phone" href="tel:+79674055548">+7 967 405-55-48</a></div></header>{open&&<><button type="button" className="desktop-menu-backdrop" aria-label="Закрыть каталог" onClick={()=>setOpen(false)}/><div className="desktop-catalog-menu" id="desktop-catalog-menu"><nav className="desktop-category-list" aria-label="Категории каталога">{categories.map(c=><button key={c.id} type="button" aria-current={active===c.id?'true':undefined} onClick={()=>setActive(c.id)}>{c.name}<span aria-hidden="true">›</span></button>)}</nav><section className="desktop-category-content"><div className="desktop-category-heading"><h2>{chosen.name}</h2><Link href={'/catalog?category='+chosen.id} onClick={()=>setOpen(false)}>Все товары →</Link></div>{shown.length?<div className="desktop-product-links">{shown.map(p=><Link key={p.id} href={'/catalog/'+p.id} onClick={()=>setOpen(false)}>{p.name}<span>{p.price?.toLocaleString('ru-RU')} ₽</span></Link>)}</div>:<p>Товары появятся здесь после наполнения каталога.</p>}</section></div></>}</>;
}
