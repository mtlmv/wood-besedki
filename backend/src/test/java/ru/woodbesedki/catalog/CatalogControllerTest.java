package ru.woodbesedki.catalog;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.beans.factory.annotation.Autowired;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT,
 properties={"spring.datasource.url=jdbc:h2:mem:catalog-test;DB_CLOSE_DELAY=-1","spring.jpa.hibernate.ddl-auto=create-drop"})
class CatalogControllerTest {
 @LocalServerPort int port;
 @Autowired CatalogService catalog;
 @Autowired ProductRepository repository;
 @Test void servesCurrentCatalogWithPrices() throws Exception {
  try (var client=HttpClient.newHttpClient()) {
   var list=client.send(HttpRequest.newBuilder(URI.create("http://localhost:"+port+"/api/products")).build(),HttpResponse.BodyHandlers.ofString());
   assertThat(list.statusCode()).isEqualTo(200);
   assertThat(list.body()).contains("photo-stol-1", "photo-tubma-4", "photo-arka-1", "photo-arka-2", "photo-skameika-1", "photo-skameika-2", "photo-krovat-3", "photo-krovat-4", "photo-krovat-5", "photo-stol-6", "photo-stul-6").doesNotContain("dining-table", "22000");
   var item=client.send(HttpRequest.newBuilder(URI.create("http://localhost:"+port+"/api/products/photo-stol-1")).build(),HttpResponse.BodyHandlers.ofString());
   assertThat(item.statusCode()).isEqualTo(200);
   assertThat(item.body()).contains("Круглый стол «Каспий»", "\"price\":13990", "\"priceFrom\":true", "\"priceUnit\":\"linear_meter\"");
   var minimum=client.send(HttpRequest.newBuilder(URI.create("http://localhost:"+port+"/api/products/photo-besedka-1")).build(),HttpResponse.BodyHandlers.ofString());
   assertThat(minimum.body()).contains("\"price\":349990", "\"priceFrom\":true");
   var light=client.send(HttpRequest.newBuilder(URI.create("http://localhost:"+port+"/api/products/photo-lustra-4")).build(),HttpResponse.BodyHandlers.ofString());
   assertThat(light.statusCode()).isEqualTo(200);
   assertThat(light.body()).contains("\"category\":\"lights\"", "\"price\":9500", "\"priceFrom\":true");
   var chair=client.send(HttpRequest.newBuilder(URI.create("http://localhost:"+port+"/api/products/photo-stul-5")).build(),HttpResponse.BodyHandlers.ofString());
   assertThat(chair.statusCode()).isEqualTo(200);
   assertThat(chair.body()).contains("Деревянный стул «Гуниб»", "\"category\":\"chairs\"", "\"price\":5300", "\"priceFrom\":false");
   for (String id : new String[]{"photo-shkaf-3","photo-shkaf-4"}) {
    var cabinet=client.send(HttpRequest.newBuilder(URI.create("http://localhost:"+port+"/api/products/"+id)).build(),HttpResponse.BodyHandlers.ofString());
    assertThat(cabinet.statusCode()).isEqualTo(200);
    assertThat(cabinet.body()).contains("\"category\":\"cabinets\"", "\"price\":59990", "\"priceFrom\":true");
   }
   ProductEntity changed=repository.findById("photo-stol-1").orElseThrow();
   assertThat(catalog.find("photo-stol-1").orElseThrow().images()).hasSize(3);
   changed.imagesJson="[\"/images/catalog/stol-1.webp\",\"/uploads/custom.webp\"]";
   changed.price=null;repository.save(changed);
   ProductEntity gazebo=repository.findById("photo-besedka-1").orElseThrow();
   gazebo.imagesJson="[\"/images/catalog/besedka-1.webp\",\"/images/catalog/besedka-1-2.webp\",\"/images/catalog/besedka-1-3.webp\"]";
   repository.save(gazebo);
   catalog.seed();
   assertThat(repository.findById("photo-stol-1").orElseThrow().price).isEqualByComparingTo("13990");
   assertThat(catalog.find("photo-stol-1").orElseThrow().images()).containsExactly(
    "/images/catalog/stol-1.webp", "/uploads/custom.webp",
    "/images/catalog/stol-1-2.webp", "/images/catalog/stol-1-3.webp");
   assertThat(catalog.find("photo-besedka-1").orElseThrow().images()).containsExactly(
    "/images/catalog/besedka-1.webp", "/images/catalog/besedka-1-2.webp");
   var missing=client.send(HttpRequest.newBuilder(URI.create("http://localhost:"+port+"/api/products/dining-table")).build(),HttpResponse.BodyHandlers.ofString());
   assertThat(missing.statusCode()).isEqualTo(404);
   catalog.visible("photo-stol-1",false);
   var hidden=client.send(HttpRequest.newBuilder(URI.create("http://localhost:"+port+"/api/products/photo-stol-1")).build(),HttpResponse.BodyHandlers.ofString());
   assertThat(hidden.statusCode()).isEqualTo(404);
   catalog.visible("photo-stol-1",true);
  }
 }
}
