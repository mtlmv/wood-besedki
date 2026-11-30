package ru.woodbesedki.order;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;
import ru.woodbesedki.catalog.CatalogService;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@RestController @RequestMapping("/api/orders")
public class OrderController {
 record Item(@NotBlank String productId, @NotBlank @Size(max=100) String material,
             @Positive @Digits(integer=6,fraction=2) BigDecimal length,
             @Positive @Digits(integer=6,fraction=2) BigDecimal width,
             @Positive @Digits(integer=6,fraction=2) BigDecimal height,
             @NotNull @Min(1) @Max(99) Integer quantity) {}
 record SavedItem(String productId, String name, String material, BigDecimal length,
                  BigDecimal width, BigDecimal height, Integer quantity, BigDecimal price, boolean priceFrom, String priceUnit) {}
 enum Fulfillment { DELIVERY, PICKUP }
 record Request(@NotBlank @Size(max=100) String firstName, @NotBlank @Size(max=100) String lastName,
                @NotBlank @Size(max=30) String phone, @NotNull Fulfillment fulfillment,
                @Size(max=500) String deliveryAddress, @Size(max=2000) String comment,
                @NotEmpty @Size(max=50) List<@NotNull @Valid Item> items) {}
 record Receipt(long id, Instant createdAt) {}

 private final OrderRepository orders;
 private final CatalogService catalog;
 private final TelegramNotifier notifier;
 private final ObjectMapper json;
 private static final Logger log=LoggerFactory.getLogger(OrderController.class);

 OrderController(OrderRepository orders, CatalogService catalog, TelegramNotifier notifier, ObjectMapper json) {
  this.orders=orders; this.catalog=catalog; this.notifier=notifier; this.json=json;
 }

 @PostMapping @ResponseStatus(HttpStatus.CREATED)
 Receipt create(@Valid @RequestBody Request request) throws JacksonException {
  String phone=request.phone().trim();
  int digits=phone.replaceAll("\\D", "").length();
  if (!phone.matches("[+0-9 ()-]{10,30}") || digits<10 || digits>15)
   throw new IllegalArgumentException("Укажите корректный номер телефона");
  if (request.items().stream().anyMatch(item -> catalog.find(item.productId()).isEmpty()))
   throw new IllegalArgumentException("В заказе есть товар, которого нет в каталоге");
  if (request.fulfillment()==Fulfillment.DELIVERY && (request.deliveryAddress()==null || request.deliveryAddress().isBlank()))
   throw new IllegalArgumentException("Укажите адрес доставки");
  String address=request.fulfillment()==Fulfillment.DELIVERY?request.deliveryAddress().trim():null;
  var items=request.items().stream().map(item -> {
   var product=catalog.find(item.productId()).orElseThrow();
   return new SavedItem(item.productId(),product.name(),item.material().trim(),item.length(),item.width(),item.height(),item.quantity(),product.price(),product.priceFrom(),product.priceUnit());
  }).toList();
  Order saved=orders.save(new Order(request.firstName().trim(),request.lastName().trim(),phone,
   request.fulfillment().name(),address,request.comment()==null?null:request.comment().trim(),json.writeValueAsString(items)));
  try { notifier.notifyOrder(saved); }
  catch (RuntimeException error) { log.error("Уведомление заказа {} осталось в очереди",saved.id,error); }
  return new Receipt(saved.id,saved.createdAt);
 }

 @ExceptionHandler(IllegalArgumentException.class) @ResponseStatus(HttpStatus.BAD_REQUEST)
 String badRequest(IllegalArgumentException error) { return error.getMessage(); }
}
