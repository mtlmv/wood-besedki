"use client";
import { createContext, useContext, useEffect, useState } from 'react';
import {usePathname} from 'next/navigation';
import { CART_KEY, parseCart, type CartItem } from '@/lib/cart';
import type {Product} from '@/lib/catalog';
const FAVORITES_KEY='wood-besedki.favorites.v1';
const Context = createContext<{items:CartItem[];products:Product[];ready:boolean;error:string;save:(items:CartItem[])=>boolean;add:(id:string,material?:string,length?:number|null,width?:number|null,height?:number|null)=>boolean;favoriteIds:string[];toggleFavorite:(id:string)=>void} | null>(null);
export function Store({children,products}:{children:React.ReactNode;products:Product[]}){
 const pathname=usePathname();
 const [catalogProducts,setCatalogProducts]=useState(products);
 const [items,setItems]=useState<CartItem[]>([]),[favoriteIds,setFavoriteIds]=useState<string[]>([]),[ready,setReady]=useState(false),[error,setError]=useState('');
 useEffect(()=>{function read(){try{setItems(parseCart(localStorage.getItem(CART_KEY)))}catch{setError('Не удалось прочитать сохранённую корзину.')}try{const saved=JSON.parse(localStorage.getItem(FAVORITES_KEY)??'[]');setFavoriteIds(Array.isArray(saved)?saved.filter((id):id is string=>typeof id==='string'&&products.some(p=>p.id===id)):[])}catch{setFavoriteIds([])}setReady(true)}read();window.addEventListener('storage',read);return()=>window.removeEventListener('storage',read)},[]);
 useEffect(()=>{let active=true;fetch('/api/products',{cache:'no-store'}).then(response=>response.ok?response.json():null).then((updated:Product[]|null)=>{if(active&&updated)setCatalogProducts(updated)}).catch(()=>{});return()=>{active=false}},[pathname]);
 function save(next:CartItem[]){try{localStorage.setItem(CART_KEY,JSON.stringify(next));setItems(next);setError('');return true}catch{setError('Браузер не разрешает сохранить корзину.');return false}}
 function add(id:string,material='Уточняется',length:number|null=null,width:number|null=null,height:number|null=null){const next=items.map(i=>({...i}));const existing=next.find(i=>i.productId===id&&i.material===material&&i.length===length&&i.width===width&&i.height===height);if(existing){if(existing.quantity>=99){setError('Максимум 99 одинаковых изделий.');return false}existing.quantity++}else next.push({productId:id,material,length,width,height,quantity:1});return save(next)}
 function toggleFavorite(id:string){if(!catalogProducts.some(p=>p.id===id))return;const next=favoriteIds.includes(id)?favoriteIds.filter(x=>x!==id):[...favoriteIds,id];try{localStorage.setItem(FAVORITES_KEY,JSON.stringify(next));setFavoriteIds(next);setError('')}catch{setError('Браузер не разрешает сохранить избранное.')}}
 return <Context.Provider value={{items,products:catalogProducts,ready,error,save,add,favoriteIds,toggleFavorite}}>{children}</Context.Provider>
}
export function useCart(){const store=useContext(Context);if(!store)throw new Error('Store missing');return store}
