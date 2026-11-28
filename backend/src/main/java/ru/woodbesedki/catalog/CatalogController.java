package ru.woodbesedki.catalog;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
@RestController @RequestMapping("/api/products")
public class CatalogController {
  public record Product(String id, String name, String category, String image, Integer price) {}
  public static final List<Product> PRODUCTS = List.of(
    new Product("dining-table","Стол обеденный","tables","/images/dining-table-1.webp",22000),
    new Product("table-set","Стол с комплектом","tables","/images/product-2.jpg",10000),
    new Product("carved-chair","Стул с резьбой","chairs","/images/product-3.jpg",3000),
    new Product("chair-set","Стулья для стола","chairs","/images/product-4.jpg",3000),
    new Product("wheel-light","Люстра «Колесо»","lights","/images/product-5.jpg",8000),
    new Product("chain-light","Люстра на цепях","lights","/images/product-6.jpg",8000),
    new Product("wood-cabinet","Шкаф из массива","cabinets","/images/product-7.jpg",14000),
    new Product("sideboard","Буфет с витриной","cabinets","/images/product-8.jpg",14000));
  @GetMapping public List<Product> list(){return PRODUCTS;}
}
