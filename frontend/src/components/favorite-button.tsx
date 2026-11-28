"use client";
import {useCart} from './store';
export default function FavoriteButton({productId}:{productId:string}){
 const {favoriteIds,toggleFavorite}=useCart();
 const selected=favoriteIds.includes(productId);
 return <button type="button" className="favorite-button" aria-label={selected?'Убрать из избранного':'Добавить в избранное'} aria-pressed={selected} onClick={()=>toggleFavorite(productId)}><svg viewBox="0 0 24 24" width="22" height="22" fill={selected?'currentColor':'none'} stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true"><path d="M20.8 8.5c0 4-4.6 7.9-8.8 11-4.2-3.1-8.8-7-8.8-11a4.9 4.9 0 0 1 8.8-3 4.9 4.9 0 0 1 8.8 3z"/></svg></button>
}
