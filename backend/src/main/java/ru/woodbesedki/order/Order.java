package ru.woodbesedki.order;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="customer_orders")
public class Order {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(nullable=false) public Instant createdAt;
 @Column(nullable=false,length=30) public String phone;
 @Column(length=100) public String firstName;
 @Column(length=100) public String lastName;
 @Column(length=20) public String fulfillment;
 @Column(length=500) public String deliveryAddress;
 @Column(length=2000) public String comment;
 @Lob @Column(nullable=false) public String itemsJson;
 @Column(length=20) public String notificationStatus = "PENDING";
 public Integer notificationAttempts = 0;
 public Instant notifiedAt;
 public Instant completedAt;
 public Instant nextNotificationAttemptAt;
 @Column(length=500) public String notificationError;
 protected Order() {}
 public Order(String firstName,String lastName,String phone,String fulfillment,String deliveryAddress,String comment,String itemsJson){this.createdAt=Instant.now();this.firstName=firstName;this.lastName=lastName;this.phone=phone;this.fulfillment=fulfillment;this.deliveryAddress=deliveryAddress;this.comment=comment;this.itemsJson=itemsJson;}
}
