import {test} from 'node:test';
import assert from 'node:assert/strict';
import {products} from '../../src/lib/catalog.ts';
import {relatedProducts} from '../../src/lib/recommendations.ts';

test('предложения начинаются с той же категории, затем идут разные товары',()=>{
 for(const current of products){
  const items=relatedProducts(current,products);
  assert.equal(items.length,14);
  assert.equal(new Set(items.map(item=>item.id)).size,14);
  assert(!items.some(item=>item.id===current.id));
  const other=items.findIndex(item=>item.category!==current.category);
  if(other!==-1)assert(items.slice(other).every(item=>item.category!==current.category));
  assert.deepEqual(relatedProducts(current,products).map(item=>item.id),items.map(item=>item.id));
 }
});
