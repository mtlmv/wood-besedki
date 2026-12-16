"use client";
import {useState} from 'react';
import {materials,type Product} from '@/lib/catalog';
import TableConfigurator from '@/components/table-configurator';
import AddToCartControl from '@/components/add-to-cart-control';
export default function Configuration({product}:{product:Product}){
 const productId=product.id;
 const [material,setMaterial]=useState(product.defaults?.material??'Дуб');
 const materialOptions=product.defaults?.material&&!materials.some(value=>value===product.defaults?.material)?[product.defaults.material,...materials]:materials;
 return <div className="configuration">{product.category==='tables'?<TableConfigurator product={product}/>:<label className="material-select">Материал<select value={material} onChange={e=>setMaterial(e.target.value)}>{materialOptions.map(value=><option key={value}>{value}</option>)}</select></label>}<div className="product-information"><details><summary>Описание</summary><div className="information-content"><p>{product.description}</p></div></details></div>{product.category!=='tables'&&<AddToCartControl productId={productId} material={material}/>}</div>
}
