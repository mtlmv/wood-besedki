"use client";
import Link from 'next/link';
import {useEffect,useState} from 'react';
const KEY='wood-besedki.storage-notice.v1';
export default function StorageNotice(){
 const [visible,setVisible]=useState(false);
 useEffect(()=>{try{setVisible(localStorage.getItem(KEY)!=='seen')}catch{setVisible(true)}},[]);
 function close(){try{localStorage.setItem(KEY,'seen')}catch{}setVisible(false)}
 if(!visible)return null;
 return <aside className="storage-notice" aria-label="Хранение данных в браузере"><p>Сайт сохраняет корзину и избранное в памяти вашего браузера. Аналитику и рекламные cookie мы не используем. <Link href="/cookies">Подробнее</Link></p><button type="button" onClick={close}>Понятно</button></aside>;
}
