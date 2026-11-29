import {test} from 'node:test';
import assert from 'node:assert/strict';
import {categories,products} from '../../src/lib/catalog.ts';

test('каждая категория наполнена, а у товаров нет опубликованных цен и размеров',()=>{
 assert.equal(categories.length,10);
 assert.equal(products.length,43);
 assert(['dining-table','table-set','carved-chair','chair-set','chain-light'].every(id=>!products.some(product=>product.id===id)));
 assert(categories.every(category=>products.some(product=>product.category===category.id)));
 assert(products.every(product=>product.price===null&&product.description&&!product.defaults));
 assert.equal(products.filter(product=>product.image.startsWith('/images/catalog/')).length,40);
});
