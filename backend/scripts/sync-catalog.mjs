import {writeFile} from 'node:fs/promises';
import {fileURLToPath} from 'node:url';
import {products} from '../../frontend/src/lib/catalog.ts';

const destination=fileURLToPath(new URL('../src/main/resources/catalog.json',import.meta.url));
await writeFile(destination,JSON.stringify(products,null,2)+'\n');
console.log(`Синхронизировано товаров: ${products.length}`);
