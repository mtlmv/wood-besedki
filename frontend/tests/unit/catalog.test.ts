import {test} from 'node:test';
import assert from 'node:assert/strict';
import {configuredPrice,products} from '../../src/lib/catalog.ts';
test('базовые цены заданы для всех опубликованных изделий',()=>assert(products.every(p=>p.price!==null&&p.price>0)));
test('изменённые размеры стола не сохраняют старую цену',()=>{
 const base={productId:'dining-table',material:'Дуб',length:220,width:90,height:75};
 assert.equal(configuredPrice(base),22000);
 assert.equal(configuredPrice({...base,width:100}),null);
});
