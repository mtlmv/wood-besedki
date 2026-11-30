export async function GET() {
 try{
  const response=await fetch(`${process.env.BACKEND_URL??'http://127.0.0.1:8080'}/api/products`,{cache:'no-store'});
  return new Response(response.body,{status:response.status,headers:{'Content-Type':'application/json','Cache-Control':'no-store'}});
 }catch{return Response.json({message:'Каталог временно недоступен'},{status:503})}
}
