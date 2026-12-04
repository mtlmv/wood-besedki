"use client";
import {useEffect,useRef,useState,type PointerEvent} from 'react';
import FavoriteButton from '@/components/favorite-button';

export default function Gallery({name,images,productId}:{name:string;images:string[];productId:string}){
 const [selected,setSelected]=useState(0);
 const [enlarged,setEnlarged]=useState(false);
 const track=useRef<HTMLDivElement>(null);
 const drag=useRef<{x:number;scroll:number}|null>(null);
 const dragged=useRef(false);
 const viewerTouch=useRef<number|null>(null);
 const goTo=(index:number)=>{
  const next=(index+images.length)%images.length;
  track.current?.scrollTo({left:next*track.current.clientWidth,behavior:'smooth'});
  setSelected(next);
 };
 useEffect(()=>{setSelected(0);if(track.current)track.current.scrollLeft=0},[productId,images.length]);
 useEffect(()=>{
  if(!enlarged)return;
  const onKey=(event:KeyboardEvent)=>{
   if(event.key==='Escape')setEnlarged(false);
   if(event.key==='ArrowLeft')goTo(selected-1);
   if(event.key==='ArrowRight')goTo(selected+1);
  };
  window.addEventListener('keydown',onKey);
  return()=>window.removeEventListener('keydown',onKey);
 },[enlarged,selected]);
 const startDrag=(event:PointerEvent<HTMLDivElement>)=>{
  if(event.pointerType==='touch'||event.button!==0)return;
  drag.current={x:event.clientX,scroll:event.currentTarget.scrollLeft};
  dragged.current=false;
  event.currentTarget.classList.add('is-dragging');
  event.currentTarget.setPointerCapture(event.pointerId);
 };
 const moveDrag=(event:PointerEvent<HTMLDivElement>)=>{
  if(!drag.current)return;
  const distance=event.clientX-drag.current.x;
  if(Math.abs(distance)>5)dragged.current=true;
  event.currentTarget.scrollLeft=drag.current.scroll-distance;
 };
 const endDrag=(event:PointerEvent<HTMLDivElement>)=>{
  if(!drag.current)return;
  drag.current=null;
  event.currentTarget.classList.remove('is-dragging');
  if(event.currentTarget.hasPointerCapture(event.pointerId))event.currentTarget.releasePointerCapture(event.pointerId);
  const next=Math.round(event.currentTarget.scrollLeft/event.currentTarget.clientWidth);
  goTo(next);
 };
 return <div className="product-gallery">
  <div className="product-photo">
   <div ref={track} className="gallery-track" aria-label={`Фото товара: ${name}`} onScroll={event=>setSelected(Math.round(event.currentTarget.scrollLeft/event.currentTarget.clientWidth))} onPointerDown={startDrag} onPointerMove={moveDrag} onPointerUp={endDrag} onPointerCancel={event=>{drag.current=null;event.currentTarget.classList.remove('is-dragging')}}>
    {images.map((src,i)=><button type="button" className="gallery-slide" key={`${src}-${i}`} aria-label={`Увеличить фото ${i+1}: ${name}`} onClick={()=>{if(dragged.current){dragged.current=false;return}setSelected(i);setEnlarged(true)}}><img src={src} alt={`${name}, ракурс ${i+1}`} width="800" height="900" draggable={false}/></button>)}
   </div>
   <FavoriteButton productId={productId}/>
   {images.length>1&&<span className="gallery-count" aria-live="polite">{selected+1} / {images.length}</span>}
  </div>
  {images.length>1&&<div className="gallery-thumbs" aria-label="Ракурсы товара">{images.map((src,i)=><button type="button" key={`${src}-${i}`} aria-label={`Показать ракурс ${i+1}`} aria-pressed={selected===i} onClick={()=>goTo(i)}><img src={src} alt="" width="100" height="100"/></button>)}</div>}
  {enlarged&&<div className="photo-viewer" role="dialog" aria-modal="true" aria-label={`Фото товара: ${name}`} onClick={event=>{if(event.target===event.currentTarget)setEnlarged(false)}}><button type="button" autoFocus aria-label="Закрыть фото" onClick={()=>setEnlarged(false)}>×</button><img src={images[selected]} alt={`${name}, увеличенный ракурс ${selected+1}`} draggable={false} onTouchStart={event=>{viewerTouch.current=event.touches[0].clientX}} onTouchEnd={event=>{if(viewerTouch.current===null)return;const distance=event.changedTouches[0].clientX-viewerTouch.current;viewerTouch.current=null;if(Math.abs(distance)>45)goTo(selected+(distance<0?1:-1))}}/></div>}
 </div>;
}
