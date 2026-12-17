package ru.woodbesedki.catalog;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
public class TelegramCatalogBot {
 private static final Logger log=LoggerFactory.getLogger(TelegramCatalogBot.class);
 private static final String PRICE_PROMPT="Введите цену: 21990 (фиксированная), от 21990 или от 21990 за погонный метр. Можно также написать: без цены.";
 private static final String MANUAL="Ввести вручную";
 private static final List<String> MATERIALS=List.of("Дуб","Сосна","Берёза","Лиственница");
 private static final List<String> CATEGORY_LABELS=List.of("Беседки","Столы","Стулья","Шкафы","Люстры","Лежаки","Кухни","Качели","Кровати","Тумбы","Арки","Скамьи");
 private static final Map<String,String> CATEGORY_NAMES=Map.ofEntries(
  Map.entry("беседки","gazebos"),Map.entry("столы","tables"),Map.entry("стулья","chairs"),
  Map.entry("шкафы","cabinets"),Map.entry("люстры","lights"),Map.entry("лежаки","loungers"),
  Map.entry("кухни","kitchens"),Map.entry("качели","swings"),Map.entry("кровати","beds"),
  Map.entry("тумбы","bedside-tables"),Map.entry("арки","arches"),Map.entry("скамьи","benches"));
 private final ru.woodbesedki.order.OrderRetention orderRetention;
 private final CatalogService catalog;
 private final ProductImages images;
 private final TelegramCursorRepository cursors;
 private final ObjectMapper json;
 private final String token;
 private final String apiBase;
 private final Set<Long> admins;
 private final HttpClient client=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
 private final Map<Long,Session> sessions=new ConcurrentHashMap<>();
 private volatile boolean commandsRegistered;

 private static class Session {
  String step,id,name,category,material,description,field;
  boolean manualInput;
  Session(String step) { this.step=step; }
 }

 TelegramCatalogBot(CatalogService catalog,ProductImages images,TelegramCursorRepository cursors,ObjectMapper json,
                    ru.woodbesedki.order.OrderRetention orderRetention,
                    @Value("${TELEGRAM_BOT_TOKEN:}") String token,
                    @Value("${TELEGRAM_ADMIN_IDS:}") String adminIds,
                    @Value("${telegram.api-base:https://api.telegram.org}") String apiBase) {
  this.orderRetention=orderRetention;this.catalog=catalog;this.images=images;this.cursors=cursors;this.json=json;this.token=token;this.apiBase=apiBase;
  this.admins=adminIds.isBlank()?Set.of():Arrays.stream(adminIds.split(",")).map(String::trim).map(Long::parseLong).collect(Collectors.toUnmodifiableSet());
 }

 @Scheduled(fixedDelayString="${telegram.poll-delay-ms:1000}",initialDelayString="${telegram.poll-initial-delay-ms:5000}")
 public void poll() {
  if (token.isBlank() || admins.isEmpty()) return;
  if (!commandsRegistered) try { registerCommands(); }
  catch (Exception error) { log.warn("Не удалось зарегистрировать команды Telegram: {}",error.getClass().getSimpleName()); }
  long botId=cursorIdForToken(token);
  TelegramCursor cursor=cursors.findById(botId).orElseGet(()->new TelegramCursor(botId));
  try {
   JsonNode response=post("getUpdates",Map.of("offset",cursor.nextOffset,"timeout",10,"allowed_updates",new String[]{"message"}));
   for (JsonNode update:response.path("result")) {
    long id=update.path("update_id").asLong();
    if (id<cursor.nextOffset) continue;
    try { process(update.path("message")); }
    catch (Exception error) { log.warn("Команда Telegram {} не выполнена: {}",id,error.getMessage()); }
    cursor.nextOffset=id+1;
    cursors.save(cursor);
   }
  } catch (Exception error) { log.warn("Не удалось опросить Telegram: {}",error.getClass().getSimpleName()); }
 }

 static long cursorIdForToken(String token) {
  int separator=token.indexOf(':');
  if(separator<1)throw new IllegalArgumentException("Неверный формат токена Telegram-бота");
  long botId=Long.parseLong(token.substring(0,separator));
  if(botId<=0)throw new IllegalArgumentException("Неверный ID Telegram-бота");
  return botId;
 }

 void registerCommands() throws Exception {
  List<Map<String,String>> commands=List.of(
   Map.of("command","list","description","Список товаров и ID"),
   Map.of("command","complete","description","Завершить заказ: добавьте номер"),
   Map.of("command","add","description","Добавить товар"),
   Map.of("command","edit","description","Изменить товар: добавьте ID"),
   Map.of("command","price","description","Изменить цену: добавьте ID"),
   Map.of("command","photo","description","Добавить фото: добавьте ID"),
   Map.of("command","hide","description","Скрыть товар: добавьте ID"),
   Map.of("command","show","description","Показать товар: добавьте ID"),
   Map.of("command","delete","description","Удалить товар: добавьте ID"),
   Map.of("command","cancel","description","Отменить действие"),
   Map.of("command","help","description","Показать подсказку"));
  for (long admin:admins) post("setMyCommands",Map.of("commands",commands,"scope",Map.of("type","chat","chat_id",admin)));
  commandsRegistered=true;
 }

 void process(JsonNode message) {
  long userId=message.path("from").path("id").asLong();
  long chatId=message.path("chat").path("id").asLong();
  if (userId==0 || chatId!=userId || !admins.contains(userId)) return;
  String input=message.path("text").asText("").trim();
  try {
   String answer=handle(userId,input,message);
   if (answer!=null) reply(chatId,answer,sessions.get(userId));
  } catch (IllegalArgumentException error) { reply(chatId,error.getMessage(),sessions.get(userId)); }
 }

 private String handle(long userId,String input,JsonNode message) {
  if (input.startsWith("/complete ")) {
   try { return orderRetention.complete(Long.parseLong(input.substring(10).trim())); }
   catch (NumberFormatException error) { throw new IllegalArgumentException("Укажите номер заказа: /complete 123"); }
  }
  if (input.equals("/cancel")) { sessions.remove(userId);return "Действие отменено. Далее: /list или /help."; }
  if (input.equals("/start") || input.equals("/help")) return """
   Управление товарами:
   /complete НОМЕР — отметить заказ завершённым
   /list — список товаров и их ID
   /add — добавить товар
   /edit ID — изменить название, описание, категорию или материал
   /price ID — изменить цену
   /photo ID — добавить фото
   /hide ID — скрыть с сайта
   /show ID — показать на сайте
   /delete ID — удалить товар
   /cancel — отменить действие

   Вместо ID укажите код товара из списка. Далее отправьте нужную команду.
   """.strip();
  if (input.equals("/list")) return catalog.allManaged().stream().limit(50)
   .map(p->p.product().id()+" — "+p.product().name()+(p.visible()?"":" (скрыт)"))
   .collect(Collectors.joining("\n"))+"\n\nДалее: /add или команда с ID нужного товара.";
  if (input.equals("/add")) { sessions.put(userId,new Session("NEW_ID"));return "Введите ID латиницей: строчные буквы, цифры и дефис (например, stol-dub-1)."; }
  if (input.startsWith("/hide ")) { String id=input.substring(6).trim();catalog.visible(id,false);return "Товар скрыт: "+id+". Далее: /show "+id+" для возврата или /list."; }
  if (input.startsWith("/show ")) { String id=input.substring(6).trim();catalog.visible(id,true);return "Товар опубликован: "+id+". Далее: /list или /edit "+id+"."; }
  if (input.startsWith("/delete ")) {
   String id=input.substring(8).trim();catalog.managed(id).orElseThrow(()->new IllegalArgumentException("Товар не найден"));
   Session session=new Session("DELETE");session.id=id;sessions.put(userId,session);
   return "Удалить товар "+id+" без возможности восстановления? Для подтверждения отправьте: УДАЛИТЬ "+id+". /cancel — отмена.";
  }
  if (input.startsWith("/price ")) {
   String id=input.substring(7).trim();catalog.managed(id).orElseThrow(()->new IllegalArgumentException("Товар не найден"));
   Session session=new Session("PRICE");session.id=id;sessions.put(userId,session);
   return PRICE_PROMPT;
  }
  if (input.startsWith("/edit ")) {
   String id=input.substring(6).trim();catalog.managed(id).orElseThrow(()->new IllegalArgumentException("Товар не найден"));
   Session session=new Session("EDIT_FIELD");session.id=id;sessions.put(userId,session);
   return "Что изменить у "+id+"? Выберите кнопку или напишите: название, описание, категория, материал или цена.";
  }
  if (input.startsWith("/photo ")) {
   String id=input.substring(7).trim();catalog.managed(id).orElseThrow(()->new IllegalArgumentException("Товар не найден"));
   Session session=new Session("PHOTO");session.id=id;sessions.put(userId,session);
   return "Отправьте фотографию товара одним сообщением. Затем при необходимости выполните /show "+id+". /cancel — отмена.";
  }
  Session session=sessions.get(userId);
  if (session==null) return "Неизвестная команда. Отправьте /help.";
  if (input.equalsIgnoreCase(MANUAL) && Set.of("NEW_CATEGORY","NEW_MATERIAL","EDIT_FIELD","EDIT_VALUE").contains(session.step)
      && (!session.step.equals("EDIT_VALUE") || Set.of("category","material").contains(session.field))) {
   session.manualInput=true;
   return switch (session.step) {
    case "NEW_CATEGORY" -> "Введите категорию вручную. Далее выберите материал.";
    case "NEW_MATERIAL" -> "Введите материал вручную. Далее введите описание.";
    case "EDIT_FIELD" -> "Напишите, что изменить: название, описание, категория, материал или цена.";
    default -> "Введите новое значение вручную.";
   };
  }
  if (session.step.equals("PHOTO")) {
   JsonNode photos=message.path("photo");
   if (!photos.isArray() || photos.isEmpty()) return "Отправьте изображение как фото Telegram.";
   String fileId=photos.get(photos.size()-1).path("file_id").asText();
   String path=downloadPhoto(fileId);
   catalog.addImage(session.id,path);
   sessions.remove(userId);
   return "Фото добавлено к "+session.id+". Далее: /show "+session.id+", если товар скрыт, или /list.";
  }
  if (input.isBlank()) return "Отправьте текст или /cancel.";
  switch (session.step) {
   case "DELETE" -> {
    if (!input.equals("УДАЛИТЬ "+session.id)) return "Для подтверждения отправьте: УДАЛИТЬ "+session.id+". /cancel — отмена.";
    images.delete(catalog.delete(session.id));sessions.remove(userId);return "Товар удалён: "+session.id+". Далее: /list или /add.";
   }
   case "NEW_ID" -> { catalog.checkNewId(input);session.id=input;session.step="NEW_NAME";return "Введите название товара."; }
   case "NEW_NAME" -> { if (input.length()>200) return "Название должно быть короче 200 символов.";session.name=input;session.step="NEW_CATEGORY";return "Выберите категорию кнопкой или введите вручную."; }
   case "NEW_CATEGORY" -> { String category=CATEGORY_NAMES.getOrDefault(input.toLowerCase(),input);if (!CatalogService.CATEGORIES.contains(category)) return "Неизвестная категория. Выберите кнопку или введите категорию вручную.";session.category=category;session.step="NEW_MATERIAL";session.manualInput=false;return "Выберите материал кнопкой или введите вручную."; }
   case "NEW_MATERIAL" -> { if (input.length()>100) return "Материал должен быть короче 100 символов.";session.material=input;session.step="NEW_DESC";session.manualInput=false;return "Введите описание товара. Далее потребуется указать цену."; }
   case "NEW_DESC" -> { session.description=input;session.step="NEW_PRICE";return PRICE_PROMPT; }
   case "NEW_PRICE" -> { Price price=parsePrice(input);try { catalog.create(session.id,session.name,session.category,session.description); } catch (IllegalArgumentException error) { sessions.remove(userId);return error.getMessage()+" Для нового товара начните /add."; }catalog.edit(session.id,"material",session.material);catalog.setPrice(session.id,price.amount(),price.from(),price.unit());sessions.remove(userId);return "Товар создан скрытым. Далее: /photo "+session.id+", затем /show "+session.id+"."; }
   case "PRICE" -> { Price price=parsePrice(input);catalog.setPrice(session.id,price.amount(),price.from(),price.unit());sessions.remove(userId);return "Цена товара "+session.id+" обновлена. Далее: проверьте карточку на сайте или отправьте /list."; }
   case "EDIT_FIELD" -> { String field=Map.of("название","name","описание","description","категория","category","материал","material","цена","price").getOrDefault(input.toLowerCase(),input);if (!Set.of("name","description","category","material","price").contains(field)) return "Выберите название, описание, категорию, материал или цену.";session.field=field;session.step="EDIT_VALUE";session.manualInput=false;return field.equals("price")?PRICE_PROMPT:Set.of("category","material").contains(field)?"Выберите новое значение кнопкой или введите вручную.":"Введите новое значение для "+input+"."; }
   case "EDIT_VALUE" -> { if (session.field.equals("price")) { Price price=parsePrice(input);catalog.setPrice(session.id,price.amount(),price.from(),price.unit()); } else catalog.edit(session.id,session.field,session.field.equals("category")?CATEGORY_NAMES.getOrDefault(input.toLowerCase(),input):input);sessions.remove(userId);return "Карточка "+session.id+" обновлена. Далее: /list или /edit "+session.id+"."; }
   default -> { sessions.remove(userId);return "Начните снова с /help."; }
  }
 }

 private record Price(BigDecimal amount,boolean from,String unit) {}
 private Price parsePrice(String input) {
  String value=input.toLowerCase(java.util.Locale.ROOT).replaceAll("\\s+","");
  if (value.equals("безцены") || value.equals("-")) return new Price(null,false,"piece");
  boolean linear=value.endsWith("запогонныйметр");
  if (linear) value=value.substring(0,value.length()-"запогонныйметр".length());
  boolean from=value.startsWith("от");
  if (from) value=value.substring(2);
  value=value.replaceFirst("(?:₽|руб(?:лей)?)$","");
  if (!value.matches("[0-9]+") || (linear&&!from)) throw new IllegalArgumentException(PRICE_PROMPT);
  BigDecimal amount=new BigDecimal(value);
  if (amount.signum()<=0 || amount.compareTo(new BigDecimal("999999999"))>0)
   throw new IllegalArgumentException("Цена должна быть от 1 до 999999999 ₽.");
  return new Price(amount,from,linear?"linear_meter":"piece");
 }

 private String downloadPhoto(String fileId) {
  try {
   String path=post("getFile",Map.of("file_id",fileId)).path("result").path("file_path").asText();
   if (path.isBlank()) throw new IllegalArgumentException("Telegram не вернул путь к фото");
   URI uri=URI.create(apiBase+"/file/bot"+token+"/"+path);
   HttpResponse<java.io.InputStream> file=client.send(HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(20)).GET().build(),HttpResponse.BodyHandlers.ofInputStream());
   if (file.statusCode()!=200) throw new IllegalArgumentException("Не удалось скачать фото из Telegram");
   try (var input=file.body()) { return images.save(input.readNBytes(10_000_001),path); }
  } catch (IllegalArgumentException error) { throw error; }
  catch (Exception error) { throw new IllegalArgumentException("Не удалось сохранить фото"); }
 }

 private Object keyboard(Session session) {
  if (session==null || session.manualInput) return Map.of("remove_keyboard",true);
  List<String> options=switch (session.step) {
   case "NEW_CATEGORY" -> CATEGORY_LABELS;
   case "NEW_MATERIAL" -> MATERIALS;
   case "EDIT_FIELD" -> List.of("Название","Описание","Категория","Материал","Цена");
   case "EDIT_VALUE" -> session.field.equals("category")?CATEGORY_LABELS:session.field.equals("material")?MATERIALS:List.of();
   default -> List.of();
  };
  if (options.isEmpty()) return Map.of("remove_keyboard",true);
  List<List<Map<String,String>>> rows=new ArrayList<>();
  for (int i=0;i<options.size();i+=2) rows.add(options.subList(i,Math.min(i+2,options.size())).stream().map(text->Map.of("text",text)).toList());
  rows.add(List.of(Map.of("text",MANUAL)));
  return Map.of("keyboard",rows,"resize_keyboard",true,"one_time_keyboard",true);
 }

 private void reply(long chatId,String text,Session session) {
  try { post("sendMessage",Map.of("chat_id",chatId,"text",text,"reply_markup",keyboard(session))); }
  catch (Exception error) { log.warn("Не удалось ответить администратору Telegram: {}",error.getClass().getSimpleName()); }
 }

 private JsonNode post(String method,Object body) throws Exception {
  HttpRequest request=HttpRequest.newBuilder(URI.create(apiBase+"/bot"+token+"/"+method))
   .timeout(Duration.ofSeconds(15)).header("Content-Type","application/json")
   .POST(HttpRequest.BodyPublishers.ofString(json.writeValueAsString(body))).build();
  HttpResponse<String> response=client.send(request,HttpResponse.BodyHandlers.ofString());
  JsonNode payload=json.readTree(response.body());
  if (response.statusCode()!=200 || !payload.path("ok").asBoolean()) throw new IllegalStateException("Telegram вернул HTTP "+response.statusCode());
  return payload;
 }
}
