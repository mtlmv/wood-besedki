"use client";
import {useState} from 'react';
export default function ProfilePage(){
 const [editing,setEditing]=useState(false);
 const [message,setMessage]=useState('');
 return <main id="main" className="page profile"><h1>Профиль</h1><section className="profile-panel"><div className="profile-avatar" aria-hidden="true">♙</div><h2>Войдите в аккаунт</h2><p>После подключения входа здесь появятся ваши заказы и контактные данные.</p>{editing?<form onSubmit={e=>{e.preventDefault();setMessage('Вход по номеру пока не подключён. Данные не отправлены и не сохранены.')}}><label>Номер телефона<input name="phone" type="tel" autoComplete="tel" required pattern="[+0-9 ()-]{10,20}" placeholder="+7 (___) ___-__-__"/></label><button className="button">Продолжить</button>{message&&<p role="status" className="profile-note">{message}</p>}</form>:<button className="button" onClick={()=>setEditing(true)}>Войти</button>}</section></main>;
}
