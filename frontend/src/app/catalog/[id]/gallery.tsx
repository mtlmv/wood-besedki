"use client";
import {useEffect,useState} from 'react';
export default function Gallery({name,images}:{name:string;images:string[]}){
 const [selected,setSelected]=useState(0);
 const [enlarged,setEnlarged]=useState(false);
 useEffect(()=>{if(!enlarged)return;const close=(event:KeyboardEvent)=>{if(event.key==='Escape')setEnlarged(false)};window.addEventListener('keydown',close);return()=>window.removeEventListener('keydown',close)},[enlarged]);
 return <div className="product-gallery"><div className="product-photo"><button type="button" className="product-photo-open" aria-label={`Увеличить фото: ${name}`} onClick={()=>setEnlarged(true)}><img src={images[selected]} alt={`${name}, ракурс ${selected+1}`} width="800" height="900"/></button></div>{images.length>1&&<div className="gallery-thumbs" aria-label="Ракурсы товара">{images.map((src,i)=><button type="button" key={src} aria-label={`Показать ракурс ${i+1}`} aria-pressed={selected===i} onClick={()=>setSelected(i)}><img src={src} alt="" width="100" height="100"/></button>)}</div>}{enlarged&&<div className="photo-viewer" role="dialog" aria-modal="true" aria-label={`Фото товара: ${name}`} onClick={event=>{if(event.target===event.currentTarget)setEnlarged(false)}}><button type="button" autoFocus aria-label="Закрыть фото" onClick={()=>setEnlarged(false)}>×</button><img src={images[selected]} alt={`${name}, увеличенный ракурс ${selected+1}`}/></div>}</div>
}
