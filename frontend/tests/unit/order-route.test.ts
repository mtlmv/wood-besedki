import {test} from 'node:test';
import assert from 'node:assert/strict';
import {POST} from '../../src/app/api/orders/route.ts';

test('заявка передаётся Java API без изменения данных',async()=>{
 const original=globalThis.fetch;
 const previous=process.env.BACKEND_URL;
 process.env.BACKEND_URL='http://backend.test:8080';
 let sent: {url:string;body:string}|undefined;
 globalThis.fetch=async (input,init)=>{sent={url:String(input),body:new TextDecoder().decode(init?.body as Uint8Array)};return Response.json({id:42,createdAt:'2026-11-29T10:00:00Z'},{status:201})};
 try{
  const body='{"firstName":"Иван","items":[{"productId":"photo-stol-1"}]}';
  const response=await POST(new Request('http://localhost/api/orders',{method:'POST',body}));
  assert.equal(response.status,201);
  assert.deepEqual(sent,{url:'http://backend.test:8080/api/orders',body});
  assert.equal((await response.json()).id,42);
 }finally{globalThis.fetch=original;if(previous===undefined)delete process.env.BACKEND_URL;else process.env.BACKEND_URL=previous}
});

test('слишком большой заказ не передаётся в Java API',async()=>{
 const original=globalThis.fetch;
 globalThis.fetch=async()=>{throw new Error('fetch must not be called')};
 try{
  const response=await POST(new Request('http://localhost/api/orders',{method:'POST',body:'x'.repeat(32_769)}));
  assert.equal(response.status,413);
 }finally{globalThis.fetch=original}
});

test('недоступный Java API возвращает понятную ошибку',async()=>{
 const original=globalThis.fetch;
 globalThis.fetch=async()=>{throw new Error('connection refused')};
 try{const response=await POST(new Request('http://localhost/api/orders',{method:'POST',body:'{}'}));assert.equal(response.status,503)}finally{globalThis.fetch=original}
});
