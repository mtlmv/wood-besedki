"use client";
import Link from 'next/link';
import {products,configuredPrice} from '@/lib/catalog';
import {useCart} from '@/components/store';
export default function Cart(){
 const {items,ready,save}=useCart();
 function change(index:number,delta:number){save(items.map((p,i)=>i===index?{...p,quantity:Math.min(99,p.quantity+delta)}:p).filter(p=>p.quantity>0))}
 const known=items.every(item=>configuredPrice(item)!==null);
 const total=items.reduce((sum,item)=>sum+(configuredPrice(item)??0)*item.quantity,0);
 return <main id="main" className="page cart"><h1>Корзина</h1><p className="subtitle">Сохраняется без регистрации</p>{!ready?<p role="status">Загрузка…</p>:!items.length?<div className="empty"><p>В корзине пока нет изделий.</p><Link className="button" href="/catalog">Перейти в каталог</Link></div>:<><div className="cart-list">{items.map((item,i)=>{const p=products.find(p=>p.id===item.productId);const price=configuredPrice(item);return <article className="cart-item" key={i}>{p&&<Link href={'/catalog/'+p.id}><img src={p.image} alt={p.name} width="118" height="125"/></Link>}<div><h2>{p?.name??'Изделие недоступно'}</h2><p>{price!==null?`${price.toLocaleString('ru-RU')} ₽`:'Стоимость уточняется'}</p>{p?.category==='tables'&&<small>{item.material}, {item.length} × {item.width} × {item.height} см</small>}<div className="quantity"><button aria-label={'Уменьшить количество '+(p?.name??'изделия')} onClick={()=>change(i,-1)}>−</button><span>{item.quantity}</span><button aria-label={'Увеличить количество '+(p?.name??'изделия')} disabled={item.quantity>=99} onClick={()=>change(i,1)}>+</button></div></div></article>})}</div><div className="total"><strong>Стоимость <span>{known?`${total.toLocaleString('ru-RU')} ₽`:'Уточнит мастер'}</span></strong><p>{known?'Без учёта доставки':'Цена изменённых параметров и доставки уточняется'}</p></div><Link className="button" href="/order">Перейти к заказу</Link><p className="cart-note">Заказ подтвердим по телефону.</p></>}</main>
}
