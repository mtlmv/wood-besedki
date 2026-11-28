export const categories = [
 {id:'gazebos', name:'Беседки'}, {id:'tables', name:'Столы'},
 {id:'chairs', name:'Стулья'}, {id:'cabinets', name:'Шкафы'},
 {id:'lights', name:'Люстры'}, {id:'loungers', name:'Лежаки'},
 {id:'kitchens', name:'Кухни'},
] as const;
export type Product = { id: string; name: string; category: string; image: string; images?: string[]; price: number | null; defaults?: {material:string;length:number;width:number;height:number} };
// Каталог подключается к Java API после согласования данных товаров.
export const products: Product[] = [
 {id:'dining-table',name:'Стол обеденный',category:'tables',image:'/images/dining-table-1.webp',images:['/images/dining-table-1.webp','/images/dining-table-2.webp','/images/dining-table-3.webp'],price:22000,defaults:{material:'Дуб',length:220,width:90,height:75}},
 {id:'table-set',name:'Стол с комплектом',category:'tables',image:'/images/product-2.jpg',price:10000},
 {id:'carved-chair',name:'Стул с резьбой',category:'chairs',image:'/images/product-3.jpg',price:3000},
 {id:'chair-set',name:'Стулья для стола',category:'chairs',image:'/images/product-4.jpg',price:3000},
 {id:'wheel-light',name:'Люстра «Колесо»',category:'lights',image:'/images/product-5.jpg',price:8000},
 {id:'chain-light',name:'Люстра на цепях',category:'lights',image:'/images/product-6.jpg',price:8000},
 {id:'wood-cabinet',name:'Шкаф из массива',category:'cabinets',image:'/images/product-7.jpg',price:14000},
 {id:'sideboard',name:'Буфет с витриной',category:'cabinets',image:'/images/product-8.jpg',price:14000},
];
export function configuredPrice(item:{productId:string;material:string;length:number|null;width:number|null;height:number|null}):number|null{
 const product=products.find(p=>p.id===item.productId);
 const d=product?.defaults;
 if(!product)return null;
 if(!d)return null;
 return item.material===d.material&&item.length===d.length&&item.width===d.width&&item.height===d.height?product.price:null;
}
