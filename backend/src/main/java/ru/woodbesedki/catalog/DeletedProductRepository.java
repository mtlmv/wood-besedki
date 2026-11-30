package ru.woodbesedki.catalog;

import org.springframework.data.jpa.repository.JpaRepository;

interface DeletedProductRepository extends JpaRepository<DeletedProductEntity,String> {}
