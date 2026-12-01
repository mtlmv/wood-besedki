"use client";
import {useState} from 'react';
import Link from 'next/link';
import {useCart} from '@/components/store';
import {materials,type Product} from '@/lib/catalog';
import TableConfigurator from '@/components/table-configurator';
export default function Configuration({product}:{product:Product}){
 const productId=product.id;
 const {add,ready}=useCart();
 const [material,setMaterial]=useState(product.defaults?.material??'Дуб');
 const materialOptions=product.defaults?.material&&!materials.some(value=>value===product.defaults?.material)?[product.defaults.material,...materials]:materials;
 const [added,setAdded]=useState(false);
 return <div className="configuration">{product.category==='tables'?<TableConfigurator product={product}/>:<label className="material-select">Материал<select value={material} onChange={e=>setMaterial(e.target.value)}>{materialOptions.map(value=><option key={value}>{value}</option>)}</select></label>}<div className="product-information"><details><summary>Описание</summary><div className="information-content"><p>{product.description}</p></div></details></div>{product.category!=='tables'&&<><button className="button" disabled={!ready} onClick={()=>setAdded(add(productId,material))}>Добавить в корзину</button>{added&&<p role="status">Добавлено. <Link href="/cart">Перейти в корзину →</Link></p>}</>}</div>
}
