package ru.woodbesedki.catalog;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity @Table(name="deleted_products")
class DeletedProductEntity {
 @Id String id;
 protected DeletedProductEntity() {}
 DeletedProductEntity(String id) { this.id=id; }
}
