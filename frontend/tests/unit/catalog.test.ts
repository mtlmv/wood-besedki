import {test} from 'node:test';
import assert from 'node:assert/strict';
import {categories,categoryImage,formatPrice,priceUnit,products,withCurrentImages} from '../../src/lib/catalog.ts';

test('фото категорий берутся из подходящих товаров и учитывают опубликованный каталог',()=>{
 assert.equal(categoryImage('tables'),'/images/catalog/stol-2.webp');
 assert.equal(categoryImage('lights'),'/images/catalog/lustri-3.webp');
 assert.equal(categoryImage('tables',products.filter(product=>product.id!=='photo-stol-2')),'/images/catalog/stol-1.webp');
});

test('удалённые ракурсы исчезают из данных API без пустой миниатюры',()=>{
 const twoPhotoIds='besedka-1 besedka-2 besedka-3 besedka-4 besedki-8 stol-3 stol-4 stol-5 shkaf-1 shkaf-4 lustri-1 lustri-3 lustra-4 kuhni-3 kuhni-4 kuhni-5 kacheli-1 kacheli-3png kacheli-4 krovat-4 krovat-5 arka-1 arka-2'.split(' ').map(id=>'photo-'+id);
 for(const id of twoPhotoIds){
  const product=products.find(item=>item.id===id)!;
  assert.equal(product.images?.length,2,id);
  const stale={...product,images:[...product.images!,product.images![1].replace('-2.webp','-3.webp')]};
  assert.deepEqual(withCurrentImages(stale).images,product.images,id);
 }
 assert.equal(products.filter(product=>product.images?.length===3).length,29);
 const product=products.find(item=>item.id==='photo-arka-1')!;
 assert.deepEqual(withCurrentImages({...product,images:[product.image,'/uploads/custom.webp','/images/catalog/arka-1-3.webp']}).images,
  [product.image,'/uploads/custom.webp','/images/catalog/arka-1-2.webp']);
});

test('категории наполнены, цены и пометки «от» соответствуют каталогу',()=>{
 assert.equal(categories.length,12);
 assert.equal(products.length,52);
 assert(['dining-table','table-set','carved-chair','chair-set','chain-light'].every(id=>!products.some(product=>product.id===id)));
 assert(!products.some(product=>product.id==='photo-lustri-2'));
 assert(!products.some(product=>product.id==='wheel-light'));
 assert(!products.some(product=>['wood-cabinet','sideboard'].includes(product.id)));
 assert(categories.every(category=>products.some(product=>product.category===category.id)));
 assert(products.every(product=>product.description&&!product.defaults));
 const byId=(id:string)=>products.find(product=>product.id===id)!;
 assert.equal(formatPrice(byId('photo-stul-1')),'6 700 ₽');
 assert.equal(formatPrice(byId('photo-stul-2')),'5 990 ₽');
 assert.equal(formatPrice(byId('photo-stol-1')),'от 13 990 ₽');
 assert.equal(formatPrice(byId('photo-stol-2')),'от 13 990 ₽');
 assert.equal(formatPrice(byId('photo-stol-5')),'от 13 990 ₽');
 assert.equal(formatPrice(byId('photo-stol-6')),'от 13 990 ₽');
 assert.equal(formatPrice(byId('photo-krovat-3')),'от 37 990 ₽');
 assert.equal(formatPrice(byId('photo-krovat-4')),'75 000 ₽');
 assert.equal(formatPrice(byId('photo-krovat-5')),'от 39 990 ₽');
 assert.equal(formatPrice(byId('photo-stul-6')),'от 21 990 ₽');
 for(const id of ['photo-arka-1','photo-arka-2'])assert.equal(formatPrice(byId(id)),'90 000 ₽');
 for(const id of ['photo-skameika-1','photo-skameika-2'])assert.equal(formatPrice(byId(id)),'от 46 990 ₽');
 assert.equal(byId('photo-arka-1').category,'arches');
 assert.equal(byId('photo-skameika-1').category,'benches');
 assert.equal(formatPrice(byId('photo-krovat-1')),'от 39 990 ₽');
 assert.equal(formatPrice(byId('photo-tubma-3')),'45 000 ₽');
 assert.equal(formatPrice(byId('photo-lustra-4')),'от 9 500 ₽');
 assert.equal(formatPrice(byId('photo-kuhni-1')),'от 45 000 до 70 000 ₽');
 assert.equal(priceUnit(byId('photo-kuhni-1')),'за метр');
 assert.equal(priceUnit(byId('photo-stol-1')),'за погонный метр');
 assert.equal(priceUnit({...byId('photo-stol-1'),priceUnit:'piece',priceFrom:false,price:21000}),null);
 assert.equal(formatPrice({...byId('photo-stol-1'),priceUnit:'piece',priceFrom:false,price:21000}),'21 000 ₽');
 assert.equal(formatPrice(byId('photo-stul-5')),'5 300 ₽');
 assert.equal(formatPrice(byId('photo-shkaf-1')),'80 000 ₽');
 assert.equal(formatPrice(byId('photo-shkaf-3')),'от 59 990 ₽');
 assert.equal(formatPrice(byId('photo-shkaf-4')),'от 59 990 ₽');
 assert.equal(formatPrice(byId('photo-stol-1')),'от 13 990 ₽');
 assert.equal(formatPrice(byId('photo-stul-3')),'от 21 990 ₽');
 assert.equal(formatPrice(byId('photo-kacheli-1')),'от 89 990 ₽');
 assert.equal(formatPrice(byId('photo-besedka-1')),'от 349 990 ₽');
 assert(products.filter(product=>product.price!==null).length===52);
 assert.equal(products.filter(product=>product.image.startsWith('/images/catalog/')).length,52);
});
