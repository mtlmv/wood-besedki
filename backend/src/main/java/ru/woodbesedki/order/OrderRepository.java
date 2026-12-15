package ru.woodbesedki.order;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.time.Instant;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
interface OrderRepository extends JpaRepository<Order,Long> {
 void deleteByCompletedAtBefore(Instant cutoff);
 @Query("select o from Order o where (o.notificationStatus = 'PENDING' or o.notificationStatus is null) and (o.nextNotificationAttemptAt is null or o.nextNotificationAttemptAt <= :now) order by o.createdAt asc")
 List<Order> findPending(@Param("now") Instant now,Pageable page);
}
