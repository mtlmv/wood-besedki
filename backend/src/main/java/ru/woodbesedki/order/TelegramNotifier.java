package ru.woodbesedki.order;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import ru.woodbesedki.catalog.CatalogService;
import tools.jackson.databind.ObjectMapper;

@Service
public class TelegramNotifier {
 private final OrderRepository orders;
 private final ObjectMapper json;
 private final CatalogService catalog;
 private final String token;
 private final String chatId;
 private final String apiBase;
 private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();

 TelegramNotifier(OrderRepository orders, ObjectMapper json, CatalogService catalog,
                  @Value("${TELEGRAM_BOT_TOKEN:}") String token,
                  @Value("${TELEGRAM_CHAT_ID:}") String chatId,
                  @Value("${telegram.api-base:https://api.telegram.org}") String apiBase) {
  this.orders=orders; this.json=json; this.catalog=catalog; this.token=token; this.chatId=chatId; this.apiBase=apiBase;
 }

 @Scheduled(fixedDelayString="${telegram.retry-delay-ms:60000}",initialDelayString="${telegram.initial-delay-ms:5000}")
 public synchronized void retryPending() {
  if (!configured()) return;
  orders.findPending(PageRequest.of(0,20)).forEach(this::send);
 }

 public synchronized void notifyOrder(Order order) {
  if (configured()) send(order);
 }

 private boolean configured() { return !token.isBlank() && !chatId.isBlank(); }

 private void send(Order order) {
  try {
   String address=apiBase+"/bot"+token+"/sendMessage";
   String message=format(order);
   for (int start=0; start<message.length(); start+=3500) {
    String body=json.writeValueAsString(new Message(chatId, message.substring(start,Math.min(start+3500,message.length()))));
    HttpRequest request=HttpRequest.newBuilder(URI.create(address)).timeout(Duration.ofSeconds(10))
     .header("Content-Type","application/json; charset=utf-8")
     .POST(HttpRequest.BodyPublishers.ofString(body)).build();
    HttpResponse<String> response=client.send(request,HttpResponse.BodyHandlers.ofString());
    if (response.statusCode()!=200 || !json.readTree(response.body()).path("ok").asBoolean())
     throw new IllegalStateException("Telegram вернул HTTP "+response.statusCode());
   }
   order.notificationStatus="SENT";
   order.notificationError=null;
   order.notifiedAt=Instant.now();
  } catch (Exception error) {
   order.notificationStatus="PENDING";
   order.notificationError=error instanceof IllegalStateException ? error.getMessage() : "Не удалось связаться с Telegram";
   if (error instanceof InterruptedException) Thread.currentThread().interrupt();
  }
  order.notificationAttempts=(order.notificationAttempts==null?0:order.notificationAttempts)+1;
  orders.save(order);
 }

 private String format(Order order) {
  StringBuilder message=new StringBuilder("Новый заказ №").append(order.id)
   .append("\nИмя: ").append(order.firstName).append(' ').append(order.lastName)
   .append("\nТелефон: ").append(order.phone)
   .append("\nПолучение: ").append("DELIVERY".equals(order.fulfillment)?"Доставка":"Самовывоз");
  if (order.deliveryAddress!=null) message.append("\nАдрес: ").append(order.deliveryAddress);
  if (order.comment!=null && !order.comment.isBlank()) message.append("\nКомментарий: ").append(order.comment);
  message.append("\nТовары:");
  for (var item : json.readTree(order.itemsJson)) {
   String productId=item.path("productId").asText();
   String name=item.path("name").asText("");
   if (name.isBlank()) name=catalog.find(productId).map(CatalogService.Product::name).orElse(productId);
   message.append("\n• ").append(name).append(" — ").append(item.path("quantity").asInt()).append(" шт.");
   String material=item.path("material").asText();
   if (!material.isBlank()) message.append(", ").append(material);
   for (String dimension : new String[]{"length","width","height"})
    if (!item.path(dimension).isNull() && !item.path(dimension).isMissingNode())
     message.append(", ").append(dimension).append(' ').append(item.path(dimension).asText()).append(" см");
   if (!item.path("price").isNull() && !item.path("price").isMissingNode()) {
    String category=catalog.find(productId).map(CatalogService.Product::category).orElse("");
    String unit=item.path("priceUnit").asText("");
    if (unit.isBlank()) unit=category.equals("tables")?"linear_meter":category.equals("kitchens")?"meter":"piece";
    message.append(", ").append(item.path("priceFrom").asBoolean()?"от ":"").append(item.path("price").asText());
    if (unit.equals("meter") && item.path("priceFrom").asBoolean() && item.path("price").asText().matches("45000(?:\\.0+)?")) message.append(" до 70000");
    message.append(" ₽ ").append(unit.equals("linear_meter")?"за погонный метр":unit.equals("meter")?"за метр":"за шт.");
   }
  }
  return message.toString();
 }

 private record Message(String chat_id,String text) {}
}
