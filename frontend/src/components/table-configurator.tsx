"use client";
import {useState} from 'react';
import Link from 'next/link';
import {useCart} from '@/components/store';
import type {Product} from '@/lib/catalog';

export default function TableConfigurator({product}:{product:Product}){
 const {add,ready}=useCart();
 const [material,setMaterial]=useState(product.defaults?.material??'Дуб');
 const [length,setLength]=useState(product.defaults?.length?.toString()??'');
 const [width,setWidth]=useState(product.defaults?.width?.toString()??'');
 const [height,setHeight]=useState(product.defaults?.height?.toString()??'');
 const [added,setAdded]=useState(false);
 const base=!!product.defaults&&material===product.defaults.material&&Number(length)===product.defaults.length&&Number(width)===product.defaults.width&&Number(height)===product.defaults.height;
 const valid=[length,width,height].every(v=>v!==''&&Number.isFinite(Number(v))&&Number(v)>0);
 return <fieldset className="table-options"><legend>Параметры стола</legend><label>Материал<select value={material} onChange={e=>setMaterial(e.target.value)}><option>Дуб</option><option>Береза</option></select></label><div className="dimension-fields">{([['Длина',length,setLength],['Ширина',width,setWidth],['Высота',height,setHeight]] as const).map(([label,value,change])=><label key={label}>{label}, см<input type="number" min="1" step="0.1" value={value} onChange={e=>change(e.target.value)} placeholder="Размер"/></label>)}</div><p className="configuration-price">{base?`${product.price?.toLocaleString('ru-RU')} ₽`:'Стоимость уточняется'}</p>{!base&&<p className="configuration-note">Стоимость сообщит мастер.</p>}<button className="button" disabled={!ready||!valid} onClick={()=>setAdded(add(product.id,material,Number(length),Number(width),Number(height)))}>Добавить в корзину</button>{added&&<p role="status">Добавлено. <Link href="/cart">Корзина →</Link></p>}</fieldset>
}
