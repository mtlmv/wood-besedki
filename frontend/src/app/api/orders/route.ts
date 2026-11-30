export async function POST(request: Request) {
 try {
  const maxBody=32_768;
  if (Number(request.headers.get('content-length'))>maxBody) return Response.json({message:'Слишком большой заказ.'},{status:413});
  const reader=request.body?.getReader();
  const chunks:Uint8Array[]=[];
  let size=0;
  if(reader) try {
   while(true){const {done,value}=await reader.read();if(done)break;size+=value.byteLength;if(size>maxBody)return Response.json({message:'Слишком большой заказ.'},{status:413});chunks.push(value)}
  }finally{reader.releaseLock()}
  const body=new Uint8Array(size);let offset=0;for(const chunk of chunks){body.set(chunk,offset);offset+=chunk.byteLength}
  const response = await fetch(`${process.env.BACKEND_URL ?? 'http://127.0.0.1:8080'}/api/orders`, {
   method: 'POST',
   headers: {'Content-Type': 'application/json'},
   body,
   cache: 'no-store',
  });
  return new Response(await response.text(), {status: response.status, headers: {'Content-Type': response.headers.get('Content-Type') ?? 'application/json'}});
 } catch {
  return Response.json({message: 'Сервер заказов сейчас недоступен.'}, {status: 503});
 }
}
