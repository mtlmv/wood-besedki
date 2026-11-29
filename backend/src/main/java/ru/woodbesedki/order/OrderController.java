package ru.woodbesedki.order;
import ru.woodbesedki.catalog.CatalogController;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/orders")
public class OrderController {
 record Item(@NotBlank @Size(max=100) String productId,@Size(max=100) String material,@Positive BigDecimal length,@Positive BigDecimal width,@Positive BigDecimal height,@Min(1) @Max(99) int quantity) {}
 enum Fulfillment { DELIVERY, PICKUP }
 record Request(@NotBlank @Size(max=100) String firstName,@NotBlank @Size(max=100) String lastName,@NotBlank @Pattern(regexp="[+0-9 ()-]{10,20}") String phone,@NotNull Fulfillment fulfillment,@Size(max=500) String deliveryAddress,@Size(max=2000) String comment,@NotEmpty @Size(max=50) List<@NotNull @Valid Item> items) {}
 record Receipt(long id,Instant createdAt) {}
 private final OrderRepository repository; private final ObjectMapper json;
 OrderController(OrderRepository repository,ObjectMapper json){this.repository=repository;this.json=json;}
 @PostMapping @ResponseStatus(HttpStatus.CREATED)
 Receipt create(@Valid @RequestBody Request request) throws JacksonException {
  Set<String> ids=CatalogController.PRODUCTS.stream().map(CatalogController.Product::id).collect(java.util.stream.Collectors.toSet());
  if(request.items().size()>50||request.items().stream().anyMatch(item->!ids.contains(item.productId())))throw new IllegalArgumentException("Неизвестный товар или слишком много позиций");
  if(request.fulfillment()==Fulfillment.DELIVERY&&(request.deliveryAddress()==null||request.deliveryAddress().isBlank()))throw new IllegalArgumentException("Укажите адрес доставки");
  Order saved=repository.save(new Order(request.firstName().trim(),request.lastName().trim(),request.phone(),request.fulfillment().name(),request.fulfillment()==Fulfillment.DELIVERY?request.deliveryAddress().trim():null,request.comment(),json.writeValueAsString(request.items())));
  return new Receipt(saved.id,saved.createdAt);
 }
 @ExceptionHandler(IllegalArgumentException.class) @ResponseStatus(HttpStatus.BAD_REQUEST)
 String badRequest(IllegalArgumentException error){return error.getMessage();}
}
