package ru.woodbesedki.order;

import static org.assertj.core.api.Assertions.assertThat;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:retention-test;DB_CLOSE_DELAY=-1","spring.jpa.hibernate.ddl-auto=create-drop","telegram.poll-initial-delay-ms=600000","telegram.initial-delay-ms=600000"})
class OrderRetentionTest {
 @Autowired OrderRepository orders;
 @Autowired OrderRetention retention;

 @Test void deletesOnlyCompletedOrdersOlderThanTwelveMonths() {
  Order old=orders.save(new Order("А","Б","+79990000000","PICKUP",null,null,"[]"));
  old.completedAt=Instant.now().minus(400,ChronoUnit.DAYS);orders.save(old);
  Order recent=orders.save(new Order("В","Г","+79990000001","PICKUP",null,null,"[]"));
  assertThat(retention.complete(recent.id)).contains("завершённым");
  Order open=orders.save(new Order("Д","Е","+79990000002","PICKUP",null,null,"[]"));
  retention.purgeCompleted();
  assertThat(orders.findById(old.id)).isEmpty();
  assertThat(orders.findById(recent.id)).isPresent();
  assertThat(orders.findById(open.id)).isPresent();
 }
}
