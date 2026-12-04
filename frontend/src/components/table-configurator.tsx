"use client";
import {useState} from 'react';
import Link from 'next/link';
import {useCart} from '@/components/store';
import {materials,type Product} from '@/lib/catalog';

export default function TableConfigurator({product}:{product:Product}){
 const {add,ready}=useCart();
 const [material,setMaterial]=useState(product.defaults?.material??'Дуб');
 const materialOptions=product.defaults?.material&&!materials.some(value=>value===product.defaults?.material)?[product.defaults.material,...materials]:materials;
 const [length,setLength]=useState(product.defaults?.length?.toString()??'');
 const [width,setWidth]=useState(product.defaults?.width?.toString()??'');
 const [height,setHeight]=useState(product.defaults?.height?.toString()??'');
 const [added,setAdded]=useState(false);
 const valid=[length,width,height].every(v=>v!==''&&Number.isFinite(Number(v))&&Number(v)>0);
 return <fieldset className="table-options"><legend>Параметры стола</legend><label>Материал<select value={material} onChange={e=>setMaterial(e.target.value)}>{materialOptions.map(value=><option key={value}>{value}</option>)}</select></label><div className="dimension-fields">{([['Длина',length,setLength],['Ширина',width,setWidth],['Высота',height,setHeight]] as const).map(([label,value,change])=><label key={label}>{label}, см<input type="number" min="1" step="0.1" value={value} onChange={e=>change(e.target.value)} placeholder="Размер"/></label>)}</div>{product.price!==null&&<p className="configuration-note">Стоимость стола по выбранным размерам уточним при подтверждении заказа.</p>}<button className="button" disabled={!ready||!valid} onClick={()=>setAdded(add(product.id,material,Number(length),Number(width),Number(height)))}>Добавить в корзину</button>{added&&<p role="status">Добавлено. <Link href="/cart">Корзина →</Link></p>}</fieldset>
}
