"use client";
import {useState} from 'react';
import Link from 'next/link';
import {useCart} from '@/components/store';
import {products} from '@/lib/catalog';

export default function Order(){
 const {items,ready}=useCart();
 const [error,setError]=useState('');
 const [fulfillment,setFulfillment]=useState<'DELIVERY'|'PICKUP'>('DELIVERY');
 const count=items.reduce((n,i)=>n+i.quantity,0);
 const word=count%10===1&&count%100!==11?'товар':count%10>=2&&count%10<=4&&(count%100<12||count%100>14)?'товара':'товаров';
 return <main id="main" className="page order"><h1>Оформить заказ</h1><p className="subtitle">Позвоним, чтобы согласовать детали</p>{ready&&!items.length?<Link className="button" href="/catalog">Выбрать изделия</Link>:<><section className="order-summary"><h2>{count} {word}</h2><div>{items.map((item,i)=><p key={i}>{products.find(p=>p.id===item.productId)?.name??'Изделие'}<span>{item.quantity} шт.</span></p>)}</div><strong>Цена после уточнения деталей</strong></section><form onSubmit={e=>{e.preventDefault();setError('Приём заявок ещё не подключён. Заявка не отправлена, корзина сохранена.')}}><label>Имя<input name="firstName" autoComplete="given-name" required maxLength={100}/></label><label>Фамилия<input name="lastName" autoComplete="family-name" required maxLength={100}/></label><label>Ваш номер телефона<input name="phone" type="tel" autoComplete="tel" required pattern="[+0-9 ()-]{10,20}" placeholder="+7 (___) ___-__-__"/></label><fieldset className="fulfillment"><legend>Как получить заказ</legend><label><input type="radio" name="fulfillment" value="DELIVERY" checked={fulfillment==='DELIVERY'} onChange={()=>setFulfillment('DELIVERY')}/>Доставка</label><label><input type="radio" name="fulfillment" value="PICKUP" checked={fulfillment==='PICKUP'} onChange={()=>setFulfillment('PICKUP')}/>Самовывоз</label></fieldset>{fulfillment==='DELIVERY'&&<><label>Адрес доставки<input name="deliveryAddress" autoComplete="street-address" required maxLength={500} placeholder="Город, улица, дом"/></label><p className="delivery-note">Стоимость доставки изготовитель сообщит по телефону.</p></>}<label>Комментарий к заказу<textarea name="comment" maxLength={2000} placeholder="Материал, размеры, пожелания"/></label><button className="button">Отправить заявку</button>{error&&<p role="alert">{error}</p>}<p className="order-note">Регистрация не нужна</p></form></>}</main>;
}
