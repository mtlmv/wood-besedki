"use client";
import {useCart} from '@/components/store';

export default function AddToCartControl({productId,material,length=null,width=null,height=null,disabled=false}:{productId:string;material:string;length?:number|null;width?:number|null;height?:number|null;disabled?:boolean}){
 const {items,add,save,ready}=useCart();
 const item=items.find(value=>value.productId===productId&&value.material===material&&value.length===length&&value.width===width&&value.height===height);
 const quantity=item?.quantity??0;
 function decrease(){if(!item)return;save(item.quantity===1?items.filter(value=>value!==item):items.map(value=>value===item?{...value,quantity:value.quantity-1}:value))}
 if(!quantity)return <button type="button" className="button" disabled={!ready||disabled} onClick={()=>add(productId,material,length,width,height)}>Добавить в корзину</button>;
 return <div className="product-quantity" aria-label="Количество в корзине"><button type="button" aria-label="Уменьшить количество" onClick={decrease}>−</button><output aria-live="polite">{quantity}</output><button type="button" aria-label="Увеличить количество" disabled={quantity>=99} onClick={()=>add(productId,material,length,width,height)}>+</button></div>;
}
