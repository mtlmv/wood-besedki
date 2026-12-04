package ru.woodbesedki.order;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;
import static org.assertj.core.api.Assertions.assertThat;
@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT, properties={"spring.datasource.url=jdbc:h2:mem:orders-test;DB_CLOSE_DELAY=-1","spring.jpa.hibernate.ddl-auto=create-drop","ORDERS_TRUST_PROXY_CLIENT_IP=true"})
class OrderControllerTest {
 @LocalServerPort int port;
 private int requestIndex;

 @Autowired OrderRepository orders;
 @Test void savesKnownProductAndRejectsUnknown() {
  String url="http://localhost:"+port+"/api/orders";
  String valid="{\"firstName\":\"Иван\",\"lastName\":\"Иванов\",\"phone\":\"+7 999 123-45-67\",\"fulfillment\":\"DELIVERY\",\"deliveryAddress\":\"Москва, Лесная 1\",\"items\":[{\"productId\":\"photo-stol-1\",\"material\":\"Дуб\",\"quantity\":1}]}";
  HttpResponse<String> created=post(url,valid);
  assertThat(created.statusCode()).isEqualTo(201);
  assertThat(orders.count()).isEqualTo(1);
  Order saved=orders.findAll().getFirst();
  assertThat(saved.firstName).isEqualTo("Иван");
  assertThat(saved.lastName).isEqualTo("Иванов");
  assertThat(saved.fulfillment).isEqualTo("DELIVERY");
  assertThat(saved.deliveryAddress).isEqualTo("Москва, Лесная 1");
  assertThat(saved.itemsJson).contains("\"price\":13990", "\"priceFrom\":true", "\"priceUnit\":\"linear_meter\"");
  assertThat(saved.notificationStatus).isEqualTo("PENDING");
  HttpResponse<String> invalid=post(url,valid.replace("photo-stol-1","missing"));
  assertThat(invalid.statusCode()).isEqualTo(400);
  assertThat(post(url,valid.replace("{\"productId\":\"photo-stol-1\",\"material\":\"Дуб\",\"quantity\":1}","null")).statusCode()).isEqualTo(400);
  assertThat(post(url,valid.replace("Москва, Лесная 1"," ")).statusCode()).isEqualTo(400);
  assertThat(post(url,valid.replace("DELIVERY","PICKUP").replace("Москва, Лесная 1"," ")).statusCode()).isEqualTo(201);
  assertThat(orders.findAll().getLast().deliveryAddress).isNull();
  assertThat(orders.count()).isEqualTo(2);
  assertThat(post(url,"x".repeat(32_769)).statusCode()).isEqualTo(413);
  assertThat(orders.count()).isEqualTo(2);
  assertThat(post(url,valid.replace("+7 999 123-45-67","          ")).statusCode()).isEqualTo(400);
  assertThat(post(url,valid.replace("photo-stol-1","dining-table")).statusCode()).isEqualTo(400);
  assertThat(orders.count()).isEqualTo(2);
 }
 private HttpResponse<String> post(String url,String body){try(var client=HttpClient.newHttpClient()){return client.send(HttpRequest.newBuilder(URI.create(url)).header("Content-Type","application/json").header("X-Wood-Client-IP","192.0.2."+(++requestIndex)).POST(HttpRequest.BodyPublishers.ofString(body)).build(),HttpResponse.BodyHandlers.ofString());}catch(Exception e){throw new RuntimeException(e);}}
}
