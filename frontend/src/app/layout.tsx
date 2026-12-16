import type { Metadata } from 'next';
import Shell from '@/components/shell';
import StorageNotice from '@/components/storage-notice';
import { Store } from '@/components/store';
import {loadProducts} from '@/lib/products-server';
import './globals.css';
export const metadata:Metadata={metadataBase:new URL('https://wood-besedki.ru'),title:'Wood Besedki (Вуд Беседки) — мебель и беседки из дерева',description:'Беседки, столы и деревянная мебель Wood Besedki. Посмотрите изделия в каталоге и отправьте заявку на изготовление.'};
export default async function Layout({children}:{children:React.ReactNode}){const products=await loadProducts();return <html lang="ru"><body><a className="skip" href="#main">Перейти к содержимому</a><Store products={products}><Shell>{children}<StorageNotice/></Shell></Store></body></html>}
