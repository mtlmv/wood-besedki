"use client";
import {useState, type FormEvent} from 'react';
import Link from 'next/link';
import {useCart} from '@/components/store';
import {formatPrice,priceUnit} from '@/lib/catalog';

export default function Order(){
 const {items,products,ready,save}=useCart();
 const [error,setError]=useState('');
 const [submitting,setSubmitting]=useState(false);
 const [receipt,setReceipt]=useState(false);
 const [fulfillment,setFulfillment]=useState<'DELIVERY'|'PICKUP'>('DELIVERY');
 const count=items.reduce((n,i)=>n+i.quantity,0);
 const word=count%10===1&&count%100!==11?'товар':count%10>=2&&count%10<=4&&(count%100<12||count%100>14)?'товара':'товаров';
 async function submit(event:FormEvent<HTMLFormElement>){
  event.preventDefault();
  if(submitting||!items.length||items.some(item=>!products.some(product=>product.id===item.productId)))return;
  setSubmitting(true);setError('');
  const form=new FormData(event.currentTarget);
  try{
   const response=await fetch('/api/orders',{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({firstName:String(form.get('firstName')).trim(),lastName:String(form.get('lastName')).trim(),phone:String(form.get('phone')).trim(),fulfillment,deliveryAddress:fulfillment==='DELIVERY'?String(form.get('deliveryAddress')).trim():null,comment:String(form.get('comment')).trim(),items})});
   if(!response.ok)throw new Error(response.status===503?'Сервер заказов сейчас недоступен. Попробуйте позже.':response.status===429?'Слишком много заявок. Попробуйте позже или свяжитесь с нами.':response.status===408?'Соединение прервалось. Проверьте заказ перед повторной отправкой.':'Не удалось отправить заказ. Проверьте данные и попробуйте ещё раз.');
   const result:unknown=await response.json();
   if(!result||typeof result!=='object'||!('id' in result)||typeof result.id!=='number')throw new Error('Сервер вернул неполный ответ. Проверьте заказ перед повторной отправкой.');
   setReceipt(true);
   if(!save([]))setError('Заказ принят, но корзина не очистилась. Не отправляйте его повторно.');
  }catch(reason){setError(reason instanceof Error?reason.message:'Не удалось отправить заказ. Попробуйте ещё раз.')}finally{setSubmitting(false)}
 }
 if(ready&&items.some(item=>!products.some(product=>product.id===item.productId)))return <main id="main" className="page order"><h1>Оформить заказ</h1><p>В корзине есть товары, которых больше нет в каталоге. Удалите их перед оформлением.</p><Link className="button" href="/cart">Вернуться в корзину</Link></main>;
 if(receipt)return <main id="main" className="page order order-success"><h1>Заказ принят</h1><p>Мы свяжемся с вами по телефону, чтобы согласовать детали{fulfillment==='DELIVERY'?' и стоимость доставки':''}.</p>{error&&<p role="alert">{error}</p>}<Link className="button" href="/catalog">Вернуться в каталог</Link></main>;
 return <main id="main" className="page order"><h1>Оформить заказ</h1><p className="subtitle">Позвоним, чтобы согласовать детали</p>{ready&&!items.length?<Link className="button" href="/catalog">Выбрать изделия</Link>:<><section className="order-summary"><h2>{count} {word}</h2><div>{items.map((item,i)=>{const product=products.find(p=>p.id===item.productId);return <div className="order-summary-item" key={i}><p>{product?.name??'Изделие'}<span>{item.quantity} шт.</span></p>{product&&formatPrice(product)&&<small>{formatPrice(product)}{priceUnit(product)?` ${priceUnit(product)}`:' за шт.'}</small>}</div>})}</div><p>Это заявка, а не оплата. Итоговая стоимость изделий с выбранными параметрами и доставки согласуется по телефону до подтверждения заказа. Сейчас деньги на сайте не списываются.</p></section><form onSubmit={submit}><label>Имя<input name="firstName" autoComplete="given-name" required maxLength={100}/></label><label>Фамилия<input name="lastName" autoComplete="family-name" required maxLength={100}/></label><label>Ваш номер телефона<input name="phone" type="tel" autoComplete="tel" required pattern="[+0-9 ()-]{10,20}" placeholder="+7 (___) ___-__-__"/></label><fieldset className="fulfillment"><legend>Как получить заказ</legend><label><input type="radio" name="fulfillment" value="DELIVERY" checked={fulfillment==='DELIVERY'} onChange={()=>setFulfillment('DELIVERY')}/>Доставка</label><label><input type="radio" name="fulfillment" value="PICKUP" checked={fulfillment==='PICKUP'} onChange={()=>setFulfillment('PICKUP')}/>Самовывоз</label></fieldset>{fulfillment==='DELIVERY'&&<><label>Адрес доставки<input name="deliveryAddress" autoComplete="street-address" required maxLength={500} placeholder="Город, улица, дом"/></label><p className="delivery-note">Стоимость доставки изготовитель сообщит по телефону.</p></>}<label>Комментарий к заказу<textarea name="comment" maxLength={2000} placeholder="Материал, размеры, пожелания"/></label><label className="order-consent"><input type="checkbox" required name="privacyConsent"/> Я ознакомился с <Link href="/privacy">политикой обработки персональных данных</Link> и согласен на обработку данных для ответа на заявку.</label><button className="button" disabled={!ready||submitting}>{submitting?'Отправляем…':'Отправить заявку'}</button>{error&&<p role="alert">{error}</p>}</form></>}</main>;
}
