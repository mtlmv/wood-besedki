package ru.woodbesedki.order;

import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import tools.jackson.databind.ObjectMapper;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT,
 properties={"spring.datasource.url=jdbc:h2:mem:telegram-test;DB_CLOSE_DELAY=-1","spring.jpa.hibernate.ddl-auto=create-drop","telegram.retry-delay-ms=600000","telegram.initial-delay-ms=600000"})
class TelegramNotifierTest {
 private static final AtomicInteger calls=new AtomicInteger();
 private static volatile String sentBody;
 private static final HttpServer telegram=startServer();
 @LocalServerPort int port;
 @Autowired OrderRepository orders;
 @Autowired TelegramNotifier notifier;
 @Autowired ObjectMapper json;

 private static HttpServer startServer() {
  try {
   HttpServer server=HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);
   server.createContext("/bottest-token/sendMessage",exchange -> {
    sentBody=new String(exchange.getRequestBody().readAllBytes(),StandardCharsets.UTF_8);
    int status=calls.incrementAndGet()==1?500:200;
    byte[] body=(status==200?"{\"ok\":true}":"{\"ok\":false}").getBytes(StandardCharsets.UTF_8);
    exchange.sendResponseHeaders(status,body.length);
    try (var out=exchange.getResponseBody()) { out.write(body); }
   });
   server.start();
   return server;
  } catch (Exception error) { throw new RuntimeException(error); }
 }

 @DynamicPropertySource static void telegramProperties(DynamicPropertyRegistry properties) {
  properties.add("TELEGRAM_BOT_TOKEN",()->"test-token");
  properties.add("TELEGRAM_CHAT_ID",()->"123");
  properties.add("telegram.api-base",()->"http://127.0.0.1:"+telegram.getAddress().getPort());
 }
 @AfterAll static void stopServer() { telegram.stop(0); }

 @Test void retriesFailedNotificationWithoutLosingOrder() throws Exception {
  String payload="{\"firstName\":\"Иван\",\"lastName\":\"Иванов\",\"phone\":\"+7 999 123-45-67\",\"fulfillment\":\"PICKUP\",\"items\":[{\"productId\":\"photo-stol-1\",\"material\":\"Дуб\",\"length\":220,\"quantity\":1},{\"productId\":\"photo-stul-1\",\"material\":\"Сосна\",\"quantity\":2}]}";
  try (var client=HttpClient.newHttpClient()) {
   var response=client.send(HttpRequest.newBuilder(URI.create("http://localhost:"+port+"/api/orders"))
    .header("Content-Type","application/json").POST(HttpRequest.BodyPublishers.ofString(payload)).build(),HttpResponse.BodyHandlers.ofString());
   assertThat(response.statusCode()).isEqualTo(201);
   assertThat(orders.count()).isEqualTo(1);
   assertThat(orders.findAll().getFirst().notificationStatus).isEqualTo("PENDING");
   assertThat(calls.get()).isZero();
   notifier.retryPending();
   Order pending=orders.findAll().getFirst();
   assertThat(pending.notificationStatus).isEqualTo("PENDING");
   assertThat(pending.nextNotificationAttemptAt).isAfter(Instant.now());
   pending.nextNotificationAttemptAt=Instant.now().minusSeconds(1);
   orders.save(pending);
   notifier.retryPending();
   assertThat(orders.findAll().getFirst().notificationStatus).isEqualTo("SENT");
   assertThat(orders.findAll().getFirst().notificationAttempts).isEqualTo(2);
   String text=json.readTree(sentBody).path("text").asText().replace('\u00a0',' ').replace('\u202f',' ');
   assertThat(text).contains("Иван", "+7 999 123-45-67", "1. Круглый стол «Каспий» — 1 шт.",
    "2. Деревянное кресло «Гуниб» — 2 шт.","Итого: от 44 178 ₽");
  }
 }
}
