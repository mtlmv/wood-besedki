package ru.woodbesedki.order;

import java.time.Instant;
import java.time.ZoneOffset;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderRetention {
 private final OrderRepository orders;
 public OrderRetention(OrderRepository orders) { this.orders=orders; }

 @Transactional
 public String complete(long id) {
  Order order=orders.findById(id).orElseThrow(()->new IllegalArgumentException("Заказ не найден: "+id));
  if (order.completedAt==null) { order.completedAt=Instant.now();orders.save(order); }
  return "Заказ №"+id+" отмечен завершённым. Удаление данных — через 12 месяцев.";
 }

 @Scheduled(cron="0 0 3 * * *")
 @Transactional
 public void purgeCompleted() {
  orders.deleteByCompletedAtBefore(Instant.now().atZone(ZoneOffset.UTC).minusMonths(12).toInstant());
 }
}
