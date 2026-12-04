package ru.woodbesedki.catalog;

import jakarta.annotation.PostConstruct;
import org.springframework.transaction.annotation.Transactional;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Service
public class CatalogService {
 public record Defaults(String material, BigDecimal length, BigDecimal width, BigDecimal height) {}
 public record Product(String id, String name, String category, String image, List<String> images,
                       String description, BigDecimal price, Boolean priceFrom, String priceUnit, Defaults defaults) {}
 public record ManagedProduct(Product product, boolean visible) {}
 public static final Set<String> CATEGORIES=Set.of("gazebos","tables","chairs","cabinets","lights",
  "loungers","kitchens","swings","beds","bedside-tables","arches","benches");

 private static final Map<String,String> PREVIOUS_NAMES=Map.ofEntries(
  Map.entry("photo-besedka-1","Беседка с резными ограждениями"),
  Map.entry("photo-besedka-2","Закрытая восьмигранная беседка"),
  Map.entry("photo-besedka-6","Резная садовая беседка"),
  Map.entry("photo-stol-1","Круглый стол с резными стульями"),
  Map.entry("photo-stol-3","Стол для большой компании"),
  Map.entry("photo-stol-4","Длинный обеденный стол"),
  Map.entry("photo-stol-5","Круглый стол для беседки"),
  Map.entry("photo-stol-6","Стол с мозаичной столешницей"),
  Map.entry("photo-stul-1","Резное деревянное кресло"),
  Map.entry("photo-stul-3","Кресло-качалка с обивкой"),
  Map.entry("photo-stul-4","Светлое кресло-качалка"),
  Map.entry("photo-stul-5","Резной деревянный стул"),
  Map.entry("photo-stul-6","Резное кресло-качалка с обивкой"),
  Map.entry("photo-shkaf-1","Деревянный буфет"),
  Map.entry("photo-shkaf-3","Широкий шкаф с деревянными фасадами"),
  Map.entry("photo-shkaf-4","Буфет с витриной и ящиками"),
  Map.entry("photo-lustri-1","Круглая люстра из дерева"),
  Map.entry("photo-lustri-3","Балка с подвесными фонарями"),
  Map.entry("photo-lustra-4","Подвесной светильник-балка"),
  Map.entry("photo-lezhak-2","Лежак с приподнятой спинкой"),
  Map.entry("photo-kuhni-2","Кухня с тёмной столешницей"),
  Map.entry("photo-kuhni-4","Кухня с широким рабочим столом"),
  Map.entry("photo-kacheli-1","Качели с резной крышей"),
  Map.entry("photo-kacheli-2","Качели с широким навесом"),
  Map.entry("photo-kacheli-4","Открытые садовые качели"),
  Map.entry("photo-krovat-1","Деревянная кровать-диван"),
  Map.entry("photo-krovat-2","Кровать с массивным изголовьем"),
  Map.entry("photo-krovat-3","Светлая кровать с реечным основанием"),
  Map.entry("photo-krovat-5","Кровать-диван с резной спинкой"),
  Map.entry("photo-arka-1","Садовая арка с решётчатыми боковинами"),
  Map.entry("photo-skameika-1","Скамья с резной спинкой"),
  Map.entry("photo-skameika-2","Удлинённая резная скамья")
 );

 private final ProductRepository repository;
 private final DeletedProductRepository deletedProducts;
 private final ObjectMapper json;

 CatalogService(ProductRepository repository,DeletedProductRepository deletedProducts,ObjectMapper json) { this.repository=repository;this.deletedProducts=deletedProducts;this.json=json; }

 @PostConstruct void seed() throws IOException {
  try (var input=new ClassPathResource("catalog.json").getInputStream()) {
   List<Product> initial=json.readValue(input,json.getTypeFactory().constructCollectionType(List.class,Product.class));
   for (int i=0;i<initial.size();i++) {
    Product product=initial.get(i);
    if (deletedProducts.existsById(product.id())) continue;
    ProductEntity entity=repository.findById(product.id()).orElse(null);
    if (entity==null) {
     entity=new ProductEntity(product.id(),product.name(),product.category(),product.image(),product.description(),i);
     entity.imagesJson=json.writeValueAsString(product.images());
     entity.material=product.defaults()==null?null:product.defaults().material();
    } else if (product.images()!=null && !product.images().isEmpty()) {
     var current=new java.util.ArrayList<>(images(entity));
     boolean changed=current.removeIf(image->image.startsWith("/images/catalog/") && !product.images().contains(image));
     for (String image:product.images()) {
      if (!current.contains(image)) {
       current.add(image);
       changed=true;
      }
     }
     if (changed) {
      entity.imagesJson=json.writeValueAsString(current);
      repository.save(entity);
     }
    }
    if (entity.name.equals(PREVIOUS_NAMES.get(product.id()))) {
     entity.name=product.name();
     repository.save(entity);
    }
    boolean priceFrom=Boolean.TRUE.equals(product.priceFrom());
    if (!Boolean.TRUE.equals(entity.priceEdited) && (!java.util.Objects.equals(entity.price,product.price()) || !java.util.Objects.equals(entity.priceFrom,priceFrom) || !java.util.Objects.equals(entity.priceUnit,product.priceUnit()))) {
     entity.price=product.price();
     entity.priceFrom=priceFrom;
     entity.priceUnit=product.priceUnit();
     repository.save(entity);
    }
   }
  }
 }

 public List<Product> all() { return repository.findByVisibleTrueOrderBySortOrderAsc().stream().map(this::toProduct).toList(); }
 public Optional<Product> find(String id) { return repository.findById(id).filter(p->p.visible).map(this::toProduct); }
 public List<ManagedProduct> allManaged() { return repository.findAll().stream().map(p->new ManagedProduct(toProduct(p),p.visible)).toList(); }
 public Optional<ManagedProduct> managed(String id) { return repository.findById(id).map(p->new ManagedProduct(toProduct(p),p.visible)); }

 public Product create(String id,String name,String category,String description) {
  checkNewId(id);
  checkName(name); checkCategory(category);
  ProductEntity product=new ProductEntity(id,name.trim(),category,"",description.trim(),(int)repository.count());
  product.visible=false;
  return toProduct(repository.save(product));
 }

 public void checkNewId(String id) {
  if (!id.matches("[a-z0-9-]{3,100}")) throw new IllegalArgumentException("ID: 3–100 строчных латинских букв, цифр и дефисов.");
  if (repository.existsById(id)) throw new IllegalArgumentException("ID уже занят: "+id+". Для изменения цены отправьте /price "+id+".");
  if (deletedProducts.existsById(id)) throw new IllegalArgumentException("Этот ID ранее удалён. Выберите другой ID.");
 }

 public Product edit(String id,String field,String value) {
  ProductEntity product=required(id);
  switch (field) {
   case "name" -> { checkName(value);product.name=value.trim(); }
   case "description" -> { if (value.length()>3000) throw new IllegalArgumentException("Описание длиннее 3000 символов");product.description=value.trim(); }
   case "category" -> { checkCategory(value);product.category=value; }
   case "material" -> { checkMaterial(value);product.material=value.trim(); }
   default -> throw new IllegalArgumentException("Можно менять только название, описание, категорию и материал");
  }
  return toProduct(repository.save(product));
 }

 private void checkMaterial(String value) {
  if (value==null || value.isBlank() || value.length()>100) throw new IllegalArgumentException("Материал: от 1 до 100 символов");
 }

 public Product setPrice(String id,BigDecimal price,boolean priceFrom,String priceUnit) {
  if (price!=null && (price.signum()<=0 || price.scale()>0 || price.compareTo(new BigDecimal("999999999"))>0))
   throw new IllegalArgumentException("Цена должна быть целым числом от 1 до 999999999 ₽");
  if (!Set.of("piece","linear_meter").contains(priceUnit) || (priceUnit.equals("linear_meter") && !priceFrom))
   throw new IllegalArgumentException("Некорректный тип цены");
  ProductEntity product=required(id);
  product.price=price;
  product.priceFrom=price!=null && priceFrom;
  product.priceUnit=priceUnit;
  product.priceEdited=true;
  return toProduct(repository.save(product));
 }

 public Product visible(String id,boolean visible) {
  ProductEntity product=required(id);
  if (visible && product.image.isBlank()) throw new IllegalArgumentException("Сначала загрузите фото товара");
  product.visible=visible;
  return toProduct(repository.save(product));
 }

 public Product addImage(String id,String path) {
  ProductEntity product=required(id);
  List<String> images=new java.util.ArrayList<>(images(product));
  if (images.size()>=10) throw new IllegalArgumentException("Максимум 10 фотографий на товар");
  images.add(path);
  product.imagesJson=json.writeValueAsString(images);
  if (product.image.isBlank()) product.image=path;
  return toProduct(repository.save(product));
 }

 @Transactional public List<String> delete(String id) {
  ProductEntity product=required(id);
  List<String> paths=images(product);
  deletedProducts.save(new DeletedProductEntity(id));
  repository.delete(product);
  return paths;
 }

 private ProductEntity required(String id) { return repository.findById(id).orElseThrow(()->new IllegalArgumentException("Товар не найден")); }
 private void checkName(String name) { if (name==null || name.isBlank() || name.length()>200) throw new IllegalArgumentException("Название: от 1 до 200 символов"); }
 private void checkCategory(String category) { if (!CATEGORIES.contains(category)) throw new IllegalArgumentException("Неизвестная категория"); }
 private List<String> images(ProductEntity entity) {
  if (entity.imagesJson==null || entity.imagesJson.equals("null")) return entity.image.isBlank()?List.of():List.of(entity.image);
  return json.readValue(entity.imagesJson,json.getTypeFactory().constructCollectionType(List.class,String.class));
 }
 private Product toProduct(ProductEntity entity) {
  String unit=entity.priceUnit!=null?entity.priceUnit:entity.category.equals("tables")?"linear_meter":entity.category.equals("kitchens")?"meter":"piece";
  Defaults defaults=entity.material==null?null:new Defaults(entity.material,null,null,null);
  return new Product(entity.id,entity.name,entity.category,entity.image,images(entity),entity.description,entity.price,Boolean.TRUE.equals(entity.priceFrom),unit,defaults);
 }
}
