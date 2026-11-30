export async function GET(_request:Request,{params}:{params:Promise<{filename:string}>}) {
 const {filename}=await params;
 if(!/^[0-9a-f-]{36}\.(jpg|png|webp)$/.test(filename))return new Response(null,{status:404});
 try{
  const response=await fetch(`${process.env.BACKEND_URL??'http://127.0.0.1:8080'}/api/product-images/${filename}`,{cache:'no-store'});
  return new Response(response.body,{status:response.status,headers:{'Content-Type':response.headers.get('Content-Type')??'application/octet-stream'}});
 }catch{return new Response(null,{status:503})}
}
