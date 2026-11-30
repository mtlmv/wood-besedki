package ru.woodbesedki.catalog;

import java.io.IOException;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.List;
import javax.imageio.ImageIO;
import javax.imageio.stream.MemoryCacheImageInputStream;
import java.awt.image.BufferedImage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@Component
public class ProductImages {
 private static final Logger log=LoggerFactory.getLogger(ProductImages.class);
 private final Path directory;
 public ProductImages(@Value("${UPLOAD_DIR:./uploads}") String directory) { this.directory=Path.of(directory).toAbsolutePath().normalize(); }

 public String save(byte[] data,String originalName) throws IOException {
  if (data.length==0 || data.length>10_000_000) throw new IllegalArgumentException("Фото должно быть меньше 10 МБ");
  BufferedImage decoded;
  try (var input=new MemoryCacheImageInputStream(new ByteArrayInputStream(data))) {
   var readers=ImageIO.getImageReaders(input);
   if (!readers.hasNext()) throw new IllegalArgumentException("Файл не является допустимым фото");
   var reader=readers.next();
   try {
    reader.setInput(input);
    if ((long)reader.getWidth(0)*reader.getHeight(0)>20_000_000L)
     throw new IllegalArgumentException("Фото слишком большое");
    decoded=reader.read(0);
   } finally { reader.dispose(); }
  }
  BufferedImage image=new BufferedImage(decoded.getWidth(),decoded.getHeight(),BufferedImage.TYPE_INT_RGB);
  var graphics=image.createGraphics();
  try { graphics.drawImage(decoded,0,0,java.awt.Color.WHITE,null); }
  finally { graphics.dispose(); }
  ByteArrayOutputStream output=new ByteArrayOutputStream();
  if (!ImageIO.write(image,"jpg",output)) throw new IllegalArgumentException("Не удалось обработать фото");
  if (output.size()>10_000_000) throw new IllegalArgumentException("Обработанное фото слишком большое");
  Files.createDirectories(directory);
  String filename=UUID.randomUUID()+".jpg";
  Files.write(directory.resolve(filename),output.toByteArray());
  return "/api/product-images/"+filename;
 }

 public void delete(List<String> paths) {
  for (String path:paths) {
   if (!path.matches("/api/product-images/[0-9a-f-]{36}\\.jpg")) continue;
   try { Files.deleteIfExists(directory.resolve(path.substring(path.lastIndexOf('/')+1))); }
   catch (IOException error) { log.warn("Не удалось удалить фото товара {}: {}",path,error.getMessage()); }
  }
 }

 @RestController @RequestMapping("/api/product-images")
 public static class Controller {
  private final ProductImages images;
  Controller(ProductImages images) { this.images=images; }
  @GetMapping("/{filename}") public ResponseEntity<FileSystemResource> get(@PathVariable String filename) {
   if (!filename.matches("[0-9a-f-]{36}\\.(jpg|png|webp)")) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
   Path file=images.directory.resolve(filename);
   if (!Files.isRegularFile(file)) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
   MediaType type=filename.endsWith(".png")?MediaType.IMAGE_PNG:filename.endsWith(".webp")?MediaType.parseMediaType("image/webp"):MediaType.IMAGE_JPEG;
   return ResponseEntity.ok().header("X-Content-Type-Options","nosniff").contentType(type).body(new FileSystemResource(file));
  }
 }
}
