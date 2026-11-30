package ru.woodbesedki.catalog;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController @RequestMapping("/api/products")
public class CatalogController {
 private final CatalogService catalog;
 CatalogController(CatalogService catalog) { this.catalog = catalog; }
 @GetMapping public List<CatalogService.Product> list() { return catalog.all(); }
 @GetMapping("/{id}") public CatalogService.Product one(@PathVariable String id) {
  return catalog.find(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Товар не найден"));
 }
}
