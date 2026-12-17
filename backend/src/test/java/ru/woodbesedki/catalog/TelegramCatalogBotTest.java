package ru.woodbesedki.catalog;

import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.CopyOnWriteArrayList;
import java.io.ByteArrayOutputStream;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import tools.jackson.databind.ObjectMapper;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:bot-test;DB_CLOSE_DELAY=-1",
 "spring.jpa.hibernate.ddl-auto=create-drop","telegram.poll-delay-ms=600000","telegram.poll-initial-delay-ms=600000"})
class TelegramCatalogBotTest {
 private static final CopyOnWriteArrayList<String> replies=new CopyOnWriteArrayList<>();
 private static final CopyOnWriteArrayList<String> commandMenus=new CopyOnWriteArrayList<>();
 private static final CopyOnWriteArrayList<String> polls=new CopyOnWriteArrayList<>();
 private static final HttpServer telegram=startServer();
 private static final Path uploads=Path.of(System.getProperty("java.io.tmpdir"),"wood-bot-test-uploads");
 @Autowired TelegramCatalogBot bot;
 @Autowired CatalogService catalog;
 @Autowired ProductImages.Controller imageController;
 @Autowired TelegramCursorRepository cursors;
 @Autowired ObjectMapper json;

 private static HttpServer startServer() {
  try {
   HttpServer server=HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);
   server.createContext("/bot123456:test-token/",exchange -> {
    if (exchange.getRequestURI().getPath().endsWith("/sendMessage")) replies.add(new String(exchange.getRequestBody().readAllBytes(),StandardCharsets.UTF_8));
    if (exchange.getRequestURI().getPath().endsWith("/setMyCommands")) commandMenus.add(new String(exchange.getRequestBody().readAllBytes(),StandardCharsets.UTF_8));
    if (exchange.getRequestURI().getPath().endsWith("/getUpdates")) polls.add(new String(exchange.getRequestBody().readAllBytes(),StandardCharsets.UTF_8));
    String body=exchange.getRequestURI().getPath().endsWith("getFile")?"{\"ok\":true,\"result\":{\"file_path\":\"photos/test.jpg\"}}":"{\"ok\":true,\"result\":[]}";
    byte[] bytes=body.getBytes(StandardCharsets.UTF_8);
    exchange.sendResponseHeaders(200,bytes.length);
    try(var out=exchange.getResponseBody()){out.write(bytes);}
   });
   server.createContext("/file/bot123456:test-token/photos/test.jpg",exchange -> {
    byte[] bytes=testPhoto();
    exchange.sendResponseHeaders(200,bytes.length);
    try(var out=exchange.getResponseBody()){out.write(bytes);}
   });
   server.start();return server;
  }catch(Exception error){throw new RuntimeException(error);}
 }

 private static byte[] testPhoto() throws java.io.IOException {
  var output=new ByteArrayOutputStream();
  ImageIO.write(new BufferedImage(2,2,BufferedImage.TYPE_INT_RGB),"jpg",output);
  return output.toByteArray();
 }

 @DynamicPropertySource static void properties(DynamicPropertyRegistry registry) {
  registry.add("TELEGRAM_BOT_TOKEN",()->"123456:test-token");
  registry.add("TELEGRAM_ADMIN_IDS",()->"42");
  registry.add("telegram.api-base",()->"http://127.0.0.1:"+telegram.getAddress().getPort());
  registry.add("UPLOAD_DIR",uploads::toString);
 }
 @AfterAll static void cleanup() throws Exception {
  telegram.stop(0);
  if(Files.isDirectory(uploads))try(var files=Files.list(uploads)){for(Path file:files.toList())Files.delete(file);}
  Files.deleteIfExists(uploads);
 }

 private void say(long user,String text) { bot.process(json.readTree("{\"from\":{\"id\":"+user+"},\"chat\":{\"id\":"+user+"},\"text\":"+json.writeValueAsString(text)+"}")); }

 @Test void cursorBelongsToBot() {
  assertThat(TelegramCatalogBot.cursorIdForToken("123456:first-token")).isEqualTo(123456L);
  assertThat(TelegramCatalogBot.cursorIdForToken("654321:second-token")).isEqualTo(654321L);
  TelegramCursor previous=new TelegramCursor(1L);
  previous.nextOffset=900L;
  cursors.save(previous);
  bot.poll();
  assertThat(json.readTree(polls.getLast()).path("offset").asLong()).isZero();
 }

 @Test void onlyAdminCanCreateEditPublishAndHide() throws Exception {
  bot.registerCommands();
  assertThat(commandMenus.getLast()).contains("list","edit","price","photo","cancel");
  say(99,"/add");say(99,"secret-product");
  assertThat(catalog.managed("secret-product")).isEmpty();
  say(42,"/add");say(42,"new-table");say(42,"Новый стол");
  assertThat(replies.getLast()).contains("Беседки","Ввести вручную");
  assertThat(json.readTree(replies.getLast()).path("reply_markup").path("keyboard").get(0).get(0).path("text").asText()).isEqualTo("Беседки");
  say(42,"Столы");
  assertThat(replies.getLast()).contains("Дуб","Берёза","Ввести вручную");
  say(42,"Дуб");say(42,"Описание стола");
  assertThat(json.readTree(replies.getLast()).path("reply_markup").path("remove_keyboard").asBoolean()).isTrue();
  say(42,"от 13 990 руб");
  assertThat(catalog.managed("new-table")).isPresent();
  assertThat(catalog.managed("new-table").orElseThrow().product().defaults().material()).isEqualTo("Дуб");
  assertThat(catalog.managed("new-table").orElseThrow().product().price()).isEqualByComparingTo("13990");
  assertThat(catalog.managed("new-table").orElseThrow().product().priceFrom()).isTrue();
  assertThat(catalog.managed("new-table").orElseThrow().product().priceUnit()).isEqualTo("piece");
  assertThat(catalog.find("new-table")).isEmpty();
  say(42,"/add");say(42,"new-table");
  say(42,"another-table");say(42,"Другой стол");say(42,"Столы");say(42,"Ввести вручную");say(42,"Ясень");say(42,"Описание");say(42,"от 21000 за погонный метр");
  assertThat(catalog.managed("another-table").orElseThrow().product().defaults().material()).isEqualTo("Ясень");
  assertThat(catalog.managed("another-table").orElseThrow().product().price()).isEqualByComparingTo("21000");
  assertThat(catalog.managed("another-table").orElseThrow().product().priceUnit()).isEqualTo("linear_meter");
  assertThat(replies.getLast()).contains("Далее:","/photo another-table");
  say(42,"/show new-table");
  assertThat(catalog.find("new-table")).isEmpty();
  say(42,"/photo new-table");
  bot.process(json.readTree("{\"from\":{\"id\":42},\"chat\":{\"id\":42},\"photo\":[{\"file_id\":\"photo-id\"}]}"));
  say(42,"/show new-table");
  assertThat(catalog.find("new-table")).isPresent();
  assertThat(catalog.find("new-table").orElseThrow().image()).startsWith("/api/product-images/");
  String filename=catalog.find("new-table").orElseThrow().image().replace("/api/product-images/","");
  assertThat(imageController.get(filename).getBody().exists()).isTrue();
  assertThat(imageController.get(filename).getHeaders().getFirst("X-Content-Type-Options")).isEqualTo("nosniff");
  say(42,"/edit new-table");say(42,"название");say(42,"Стол из дерева");
  assertThat(catalog.find("new-table").orElseThrow().name()).isEqualTo("Стол из дерева");
  say(42,"/edit new-table");say(42,"Материал");say(42,"Берёза");
  assertThat(catalog.find("new-table").orElseThrow().defaults().material()).isEqualTo("Берёза");
  say(42,"/price new-table");say(42,"22000");
  assertThat(catalog.find("new-table").orElseThrow().price()).isEqualByComparingTo("22000");
  assertThat(catalog.find("new-table").orElseThrow().priceFrom()).isFalse();
  assertThat(catalog.find("new-table").orElseThrow().priceUnit()).isEqualTo("piece");
  assertThat(replies.getLast()).contains("Далее:");
  say(42,"/edit new-table");say(42,"цена");say(42,"без цены");
  assertThat(catalog.find("new-table").orElseThrow().price()).isNull();
  say(42,"/price photo-stol-1");say(42,"от 25000 за погонный метр");
  catalog.seed();
  assertThat(catalog.find("photo-stol-1").orElseThrow().price()).isEqualByComparingTo("25000");
  assertThat(catalog.find("photo-stol-1").orElseThrow().priceUnit()).isEqualTo("linear_meter");
  say(42,"/hide new-table");
  assertThat(catalog.find("new-table")).isEmpty();
  say(99,"/delete new-table");
  assertThat(catalog.managed("new-table")).isPresent();
  say(42,"/delete new-table");
  say(42,"УДАЛИТЬ другой-товар");
  assertThat(catalog.managed("new-table")).isPresent();
  say(42,"УДАЛИТЬ new-table");
  assertThat(catalog.managed("new-table")).isEmpty();
  assertThat(Files.exists(uploads.resolve(filename))).isFalse();
  say(42,"/delete photo-stol-1");
  say(42,"/cancel");
  assertThat(catalog.managed("photo-stol-1")).isPresent();
  say(42,"/delete photo-stol-1");say(42,"УДАЛИТЬ photo-stol-1");
  catalog.seed();
  assertThat(catalog.managed("photo-stol-1")).isEmpty();
 }
}
