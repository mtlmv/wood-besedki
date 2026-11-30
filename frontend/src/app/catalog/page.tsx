import Catalog from '@/components/catalog';
import {loadProducts} from '@/lib/products-server';
export default async function Page({searchParams}:{searchParams:Promise<{category?:string;search?:string;q?:string}>}){const params=await searchParams;return <Catalog products={await loadProducts()} selected={params.category} search={params.search==='1'} initialQuery={params.q??''}/>}
