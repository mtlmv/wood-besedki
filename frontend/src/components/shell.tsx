"use client";
import Link from 'next/link';
import {useEffect,useRef,useState} from 'react';
import {usePathname} from 'next/navigation';
import {useCart} from './store';
import DesktopHeader from './desktop-header';
import BrandMark from './brand-mark';

function Icon({name}:{name:'home'|'catalog'|'cart'|'heart'|'contact'|'search'}){
 const paths={
  home:<path d="m3 11 9-8 9 8v9a1 1 0 0 1-1 1h-5v-6H9v6H4a1 1 0 0 1-1-1z"/>,
  catalog:<><rect x="3" y="3" width="7" height="7" rx="1"/><rect x="14" y="3" width="7" height="7" rx="1"/><rect x="3" y="14" width="7" height="7" rx="1"/><rect x="14" y="14" width="7" height="7" rx="1"/></>,
  cart:<><path d="M2 4h2l2.2 11h12.5l2.2-8H5"/><circle cx="9" cy="20" r="1"/><circle cx="18" cy="20" r="1"/></>,
  heart:<path d="M20.8 8.5c0 4-4.6 7.9-8.8 11-4.2-3.1-8.8-7-8.8-11a4.9 4.9 0 0 1 8.8-3 4.9 4.9 0 0 1 8.8 3z"/>,
  contact:<><path d="M20 11.5a8 8 0 0 1-8 8 8.6 8.6 0 0 1-3.4-.7L4 20l1.2-4.6A8 8 0 1 1 20 11.5z"/><path d="M8.5 11.5h7"/></>,
  search:<><circle cx="10.5" cy="10.5" r="6.5"/><path d="m16 16 5 5"/></>,
 };
 return <svg viewBox="0 0 24 24" width="25" height="25" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">{paths[name]}</svg>;
}
function ContactIcon({name}:{name:'telegram'|'whatsapp'}){return name==='telegram'?<svg viewBox="0 0 24 24" width="24" height="24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true"><path d="m21 3-3.3 18-6.1-4.4-3.2 2.2.5-4.3L21 3 3 10.5l5.4 2.1"/></svg>:<svg viewBox="0 0 24 24" width="24" height="24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true"><path d="M20.3 11.6a8.3 8.3 0 0 1-12.2 7.3L3 20l1.2-4.9a8.3 8.3 0 1 1 16.1-3.5z"/><path d="M8.7 8.3c-.5.2-.9 1-.8 1.6.2 1.6 2.6 4.5 5 5.4 1.2.4 2.6.1 2.9-.7l-1.9-1.1-1.1.7c-1.2-.5-2.2-1.5-2.8-2.7l.7-1.1z"/></svg>}

export default function Shell({children}:{children:React.ReactNode}){
 const path=usePathname(),home=path==='/',catalog=path.startsWith('/catalog'),cart=path==='/cart',order=path==='/order';
 const [searchOpen,setSearchOpen]=useState(false);
 const [contactOpen,setContactOpen]=useState(false);
 const searchInput=useRef<HTMLInputElement>(null);
 const {items,error}=useCart();
 const count=items.reduce((n,i)=>n+i.quantity,0);
 useEffect(()=>{setSearchOpen(false);setContactOpen(false)},[path]);
 useEffect(()=>{if(searchOpen)searchInput.current?.focus()},[searchOpen]);
 useEffect(()=>{if(!searchOpen&&!contactOpen)return;function onKey(event:KeyboardEvent){if(event.key==='Escape'){setSearchOpen(false);setContactOpen(false)}}window.addEventListener('keydown',onKey);return()=>window.removeEventListener('keydown',onKey)},[searchOpen,contactOpen]);
 return <>
  <header className="site-header mobile-header">
   <Link className="brand-link" href="/" aria-label="Wood Besedki — главная"><BrandMark/></Link>
   {!catalog&&!order&&<button type="button" className="mobile-search-trigger" aria-label="Поиск товаров" aria-expanded={searchOpen} aria-controls="mobile-search-panel" onClick={()=>{setContactOpen(false);setSearchOpen(v=>!v)}}><Icon name="search"/><span>Поиск</span></button>}
   {!catalog&&!order&&<div id="mobile-search-panel" className="mobile-search-panel" inert={!searchOpen} aria-hidden={!searchOpen}>
    <form action="/catalog" method="get"><input ref={searchInput} type="search" name="q" aria-label="Поиск по каталогу" placeholder="Название товара"/><button type="submit">Найти</button></form>
   </div>}
  </header>
  <DesktopHeader/>{children}<footer className="legal-footer"><a href="/privacy">Конфиденциальность</a><a href="/terms">Условия использования</a><a href="/cookies">Хранение данных</a></footer>{error&&<p className="global-error" role="alert">{error}</p>}
  <nav className="bottom-nav" aria-label="Основная навигация">
   <Link aria-current={home?'page':undefined} href="/"><Icon name="home"/><span>Главная</span></Link>
   <Link aria-current={catalog?'page':undefined} href="/catalog" onClick={()=>{setSearchOpen(false);setContactOpen(false)}}><Icon name="catalog"/><span>Каталог</span></Link>
   <Link aria-current={path==='/favorites'?'page':undefined} href="/favorites"><Icon name="heart"/><span>Избранное</span></Link>
   <Link aria-current={cart?'page':undefined} href="/cart"><Icon name="cart"/><span>Корзина{count>0?` (${count})`:''}</span></Link>
   <button type="button" aria-expanded={contactOpen} aria-controls="contact-panel" onClick={()=>{setSearchOpen(false);setContactOpen(v=>!v)}}><Icon name="contact"/><span>Связаться</span></button>
  </nav>
  {contactOpen&&<><button type="button" className="contact-backdrop" aria-label="Закрыть контакты" onClick={()=>setContactOpen(false)}/><section id="contact-panel" className="contact-panel" aria-label="Способы связи"><div className="contact-panel-heading"><h2>Связаться с нами</h2><button type="button" aria-label="Закрыть" onClick={()=>setContactOpen(false)}>×</button></div><a className="contact-row" href="https://wa.me/79674055548" target="_blank" rel="noopener noreferrer"><span className="contact-row-icon whatsapp"><ContactIcon name="whatsapp"/></span><span>WhatsApp<strong>+7 967 405-55-48</strong></span></a><a className="contact-row" href="https://t.me/+79674055548" target="_blank" rel="noopener noreferrer"><span className="contact-row-icon telegram"><ContactIcon name="telegram"/></span><span>Telegram<strong>+7 967 405-55-48</strong></span></a></section></>}
 </>;
}
