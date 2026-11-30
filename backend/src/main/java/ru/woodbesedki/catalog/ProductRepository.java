package ru.woodbesedki.catalog;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

interface ProductRepository extends JpaRepository<ProductEntity,String> {
 List<ProductEntity> findByVisibleTrueOrderBySortOrderAsc();
}
