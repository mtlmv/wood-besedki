"use client";
import {useState} from 'react';
import Link from 'next/link';
import {useCart} from '@/components/store';
import {products} from '@/lib/catalog';
import TableConfigurator from '@/components/table-configurator';
export default function Configuration({productId}:{productId:string}){
 const product=products.find(p=>p.id===productId)!;
 const {add,ready}=useCart();
 const [material,setMaterial]=useState('Дуб');
 const [added,setAdded]=useState(false);
 return <div className="configuration">{product.category==='tables'?<TableConfigurator product={product}/>:<details className="material-picker"><summary><span><small>Материал</small><strong>{material}</strong></span><b>Выбрать ⌄</b></summary><label>Желаемая порода дерева<input value={material} maxLength={100} onChange={e=>setMaterial(e.target.value)}/></label></details>}<div className="product-information"><details><summary>Описание</summary><div className="information-content"><p>{product.description}</p></div></details></div>{product.category!=='tables'&&<><button className="button" disabled={!ready} onClick={()=>setAdded(add(productId,material))}>Добавить в корзину</button>{added&&<p role="status">Добавлено. <Link href="/cart">Перейти в корзину →</Link></p>}</>}</div>
}
