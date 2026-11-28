"use client";
import {useState} from 'react';
export default function Gallery({name,images}:{name:string;images:string[]}){
 const [selected,setSelected]=useState(0);
 return <div className="product-gallery"><div className="product-photo"><img src={images[selected]} alt={`${name}, ракурс ${selected+1}`} width="800" height="900"/><span className="handmade-badge">РУЧНАЯ РАБОТА</span></div>{images.length>1&&<div className="gallery-thumbs" aria-label="Ракурсы товара">{images.map((src,i)=><button type="button" key={src} aria-label={`Показать ракурс ${i+1}`} aria-pressed={selected===i} onClick={()=>setSelected(i)}><img src={src} alt="" width="100" height="100"/></button>)}</div>}</div>
}
