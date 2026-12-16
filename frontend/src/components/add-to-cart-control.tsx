"use client";
import {useCart} from '@/components/store';

export default function AddToCartControl({productId,material,length=null,width=null,height=null,disabled=false}:{productId:string;material:string;length?:number|null;width?:number|null;height?:number|null;disabled?:boolean}){
 const {items,add,ready}=useCart();
 const item=items.find(value=>value.productId===productId&&value.material===material&&value.length===length&&value.width===width&&value.height===height);
 const quantity=item?.quantity??0;
 if(!quantity)return <button type="button" className="button" disabled={!ready||disabled} onClick={()=>add(productId,material,length,width,height)}>Добавить в корзину</button>;
 return <button type="button" className="button button-in-cart" disabled>В корзине</button>;
}
