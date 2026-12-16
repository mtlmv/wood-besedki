import Catalog from '@/components/catalog';
import {loadProducts} from '@/lib/products-server';
import {categories} from '@/lib/catalog';
import type {Metadata} from 'next';
type SearchParams=Promise<{category?:string;search?:string;q?:string}>;
export async function generateMetadata({searchParams}:{searchParams:SearchParams}):Promise<Metadata>{
 const params=await searchParams;
 const category=categories.find(value=>value.id===params.category);
 const path=category?`/catalog?category=${category.id}`:'/catalog';
 return {
  title:category?`${category.name} — каталог Wood Besedki`:'Каталог деревянных изделий — Wood Besedki',
  description:category?`${category.name} Wood Besedki: фотографии и описания изделий. Выберите модель и отправьте заявку на изготовление.`:'Беседки, столы, стулья и другие изделия из дерева. Фотографии и описания в каталоге Wood Besedki.',
  alternates:{canonical:path},
  robots:params.q?{index:false,follow:true}:undefined,
 };
}
export default async function Page({searchParams}:{searchParams:SearchParams}){const params=await searchParams;return <Catalog products={await loadProducts()} selected={params.category} search={params.search==='1'} initialQuery={params.q??''}/>}
