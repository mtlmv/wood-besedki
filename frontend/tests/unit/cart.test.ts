import { test } from 'node:test';
import assert from 'node:assert/strict';
import { parseCart } from '../../src/lib/cart.ts';
const item = {productId:'table',material:'Дуб',length:120,width:80,height:75,quantity:2};
test('корзина сохраняет выбранные параметры после сериализации',()=>assert.deepEqual(parseCart(JSON.stringify([item])),[item]));
test('повреждённое хранилище не ломает сайт',()=>{for(const raw of ['{','null','{}','[null]'])assert.deepEqual(parseCart(raw),[])});
test('невалидные количества и размеры отбрасываются',()=>assert.deepEqual(parseCart(JSON.stringify([{...item,quantity:-1},{...item,width:0},item])),[item]));

test('размеры можно согласовать с мастером после заявки',()=>assert.equal(parseCart(JSON.stringify([{...item,length:null,width:null,height:null}])).length,1));
