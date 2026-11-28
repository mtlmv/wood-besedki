"use client";
import Link from 'next/link';
import {usePathname} from 'next/navigation';
import {useCart} from './store';
import DesktopHeader from './desktop-header';

function Icon({name}:{name:'home'|'catalog'|'cart'|'heart'|'user'|'search'}){
 const paths={
  home:<><path d="m3 11 9-8 9 8v9a1 1 0 0 1-1 1h-5v-6H9v6H4a1 1 0 0 1-1-1z"/></>,
  catalog:<><rect x="3" y="3" width="7" height="7" rx="1"/><rect x="14" y="3" width="7" height="7" rx="1"/><rect x="3" y="14" width="7" height="7" rx="1"/><rect x="14" y="14" width="7" height="7" rx="1"/></>,
  cart:<><path d="M2 4h2l2.2 11h12.5l2.2-8H5"/><circle cx="9" cy="20" r="1"/><circle cx="18" cy="20" r="1"/></>,
  heart:<path d="M20.8 8.5c0 4-4.6 7.9-8.8 11-4.2-3.1-8.8-7-8.8-11a4.9 4.9 0 0 1 8.8-3 4.9 4.9 0 0 1 8.8 3z"/>,
  user:<><circle cx="12" cy="8" r="4"/><path d="M4 21c0-4.5 3-7 8-7s8 2.5 8 7"/></>,
  search:<><circle cx="10.5" cy="10.5" r="6.5"/><path d="m16 16 5 5"/></>,
 };
 return <svg viewBox="0 0 24 24" width="25" height="25" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">{paths[name]}</svg>;
}
function ContactIcon({name}:{name:'telegram'|'whatsapp'}){return name==='telegram'?<svg viewBox="0 0 24 24" width="21" height="21" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true"><path d="m21 3-3.3 18-6.1-4.4-3.2 2.2.5-4.3L21 3 3 10.5l5.4 2.1"/></svg>:<svg viewBox="0 0 24 24" width="21" height="21" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true"><path d="M20.3 11.6a8.3 8.3 0 0 1-12.2 7.3L3 20l1.2-4.9a8.3 8.3 0 1 1 16.1-3.5z"/><path d="M8.7 8.3c-.5.2-.9 1-.8 1.6.2 1.6 2.6 4.5 5 5.4 1.2.4 2.6.1 2.9-.7l-1.9-1.1-1.1.7c-1.2-.5-2.2-1.5-2.8-2.7l.7-1.1z"/></svg>}

export default function Shell({children}:{children:React.ReactNode}){
 const path=usePathname(),home=path==='/',catalog=path.startsWith('/catalog'),cart=path==='/cart';
 const {items,error}=useCart();
 const count=items.reduce((n,i)=>n+i.quantity,0);
 return <><header className={home?'site-header home-header':'site-header centered-header'}><Link className="brand" href="/">WOOD<span>BESEDKI</span></Link>{home&&<div className="header-contacts"><button type="button" className="contact-icon" disabled title="Telegram: ссылка появится позже" aria-label="Telegram: скоро"><ContactIcon name="telegram"/></button><a className="contact-icon" href="https://wa.me/79674055548" target="_blank" rel="noopener noreferrer" aria-label="Написать в WhatsApp" title="Написать в WhatsApp"><ContactIcon name="whatsapp"/></a></div>}</header><DesktopHeader/>{children}{error&&<p className="global-error" role="alert">{error}</p>}<nav className="bottom-nav" aria-label="Основная навигация"><Link aria-current={home?'page':undefined} href="/"><Icon name="home"/><span>Главная</span></Link><Link aria-current={catalog?'page':undefined} href="/catalog"><Icon name="catalog"/><span>Каталог</span></Link><Link aria-current={cart?'page':undefined} href="/cart"><Icon name="cart"/><span>Корзина{count>0?` (${count})`:''}</span></Link><Link aria-current={path==='/favorites'?'page':undefined} href="/favorites"><Icon name="heart"/><span>Избранное</span></Link><Link aria-current={path==='/profile'?'page':undefined} href="/profile"><Icon name="user"/><span>Профиль</span></Link></nav></>;
}
