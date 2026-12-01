package ru.woodbesedki.catalog;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity @Table(name="products")
class ProductEntity {
 @Id @Column(length=100) String id;
 @Column(nullable=false,length=200) String name;
 @Column(nullable=false,length=100) String category;
 @Column(nullable=false,length=500) String image;
 @Column(length=3000) String description;
 @Column(length=100) String material;
 @Column(length=3000) String imagesJson;
 BigDecimal price;
 Boolean priceFrom;
 String priceUnit;
 Boolean priceEdited;
 @Column(nullable=false) boolean visible=true;
 @Column(nullable=false) int sortOrder;
 protected ProductEntity() {}
 ProductEntity(String id,String name,String category,String image,String description,int sortOrder) {
  this.id=id;this.name=name;this.category=category;this.image=image;this.description=description;this.sortOrder=sortOrder;
 }
}
