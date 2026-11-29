export async function POST(request: Request) {
 try {
  const response = await fetch(`${process.env.BACKEND_URL ?? 'http://127.0.0.1:8080'}/api/orders`, {
   method: 'POST',
   headers: {'Content-Type': 'application/json'},
   body: await request.text(),
   cache: 'no-store',
  });
  return new Response(await response.text(), {status: response.status, headers: {'Content-Type': response.headers.get('Content-Type') ?? 'application/json'}});
 } catch {
  return Response.json({message: 'Сервер заказов сейчас недоступен.'}, {status: 503});
 }
}
