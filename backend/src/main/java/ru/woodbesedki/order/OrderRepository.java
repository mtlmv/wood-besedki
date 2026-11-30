package ru.woodbesedki.order;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
interface OrderRepository extends JpaRepository<Order,Long> {
 @Query("select o from Order o where o.notificationStatus = 'PENDING' or o.notificationStatus is null order by o.createdAt asc")
 List<Order> findPending(Pageable page);
}
