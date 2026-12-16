"use client";
import {useState} from 'react';
import {materials,type Product} from '@/lib/catalog';
import AddToCartControl from '@/components/add-to-cart-control';

export default function TableConfigurator({product}:{product:Product}){
 const [material,setMaterial]=useState(product.defaults?.material??'Дуб');
 const materialOptions=product.defaults?.material&&!materials.some(value=>value===product.defaults?.material)?[product.defaults.material,...materials]:materials;
 const [length,setLength]=useState(product.defaults?.length?.toString()??'');
 const [width,setWidth]=useState(product.defaults?.width?.toString()??'');
 const [height,setHeight]=useState(product.defaults?.height?.toString()??'');
 const valid=[length,width,height].every(v=>v!==''&&Number.isFinite(Number(v))&&Number(v)>0);
 return <fieldset className="table-options"><legend>Параметры стола</legend><label>Материал<select value={material} onChange={e=>setMaterial(e.target.value)}>{materialOptions.map(value=><option key={value}>{value}</option>)}</select></label><div className="dimension-fields">{([['Длина',length,setLength],['Ширина',width,setWidth],['Высота',height,setHeight]] as const).map(([label,value,change])=><label key={label}>{label}, см<input type="number" min="1" step="0.1" value={value} onChange={e=>change(e.target.value)} placeholder="Размер"/></label>)}</div>{product.price!==null&&<p className="configuration-note">Стоимость стола по выбранным размерам уточним при подтверждении заказа.</p>}<AddToCartControl productId={product.id} material={material} length={valid?Number(length):null} width={valid?Number(width):null} height={valid?Number(height):null} disabled={!valid}/></fieldset>
}
