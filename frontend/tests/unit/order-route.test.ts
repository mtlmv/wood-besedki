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

test('адрес покупателя передаётся только в допустимом формате',async()=>{
 const original=globalThis.fetch;
 const headers:string[]=[];
 globalThis.fetch=async (_input,init)=>{headers.push(new Headers(init?.headers).get('X-Wood-Client-IP')??'');return Response.json({id:1},{status:201})};
 try{
  for(const address of ['192.0.2.1','spoofed; value']){
   const response=await POST(new Request('http://localhost/api/orders',{method:'POST',headers:{'X-Wood-Client-IP':address},body:'{}'}));
   assert.equal(response.status,201);
  }
  assert.deepEqual(headers,['192.0.2.1','']);
 }finally{globalThis.fetch=original}
});

test('зависшая передача тела заказа завершается по тайм-ауту',async()=>{
 const originalTimeout=globalThis.setTimeout;
 const originalFetch=globalThis.fetch;
 globalThis.setTimeout=((...args:Parameters<typeof setTimeout>)=>originalTimeout(args[0],args[1]===15_000?5:args[1],...args.slice(2))) as typeof setTimeout;
 globalThis.fetch=async()=>{throw new Error('fetch must not be called')};
 try{
  const body=new ReadableStream<Uint8Array>({start(controller){controller.enqueue(new Uint8Array([123]))}});
  const request=new Request('http://localhost/api/orders',{method:'POST',body,duplex:'half'} as RequestInit & {duplex:'half'});
  const response=await POST(request);
  assert.equal(response.status,408);
 }finally{globalThis.setTimeout=originalTimeout;globalThis.fetch=originalFetch}
});
