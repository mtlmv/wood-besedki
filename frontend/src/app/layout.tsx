import type { Metadata } from 'next';
import Shell from '@/components/shell';
import { Store } from '@/components/store';
import './globals.css';
export const metadata:Metadata={title:'Wood Besedki — мебель и беседки из дерева',description:'Мебель из массива ручной работы. Каталог и заявка на изготовление.'};
export default function Layout({children}:{children:React.ReactNode}){return <html lang="ru"><body><a className="skip" href="#main">Перейти к содержимому</a><Store><Shell>{children}</Shell></Store></body></html>}
