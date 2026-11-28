import Catalog from '@/components/catalog';
export default async function Page({searchParams}:{searchParams:Promise<{category?:string;search?:string;q?:string}>}){const params=await searchParams;return <Catalog selected={params.category} search={params.search==='1'} initialQuery={params.q??''}/>}
