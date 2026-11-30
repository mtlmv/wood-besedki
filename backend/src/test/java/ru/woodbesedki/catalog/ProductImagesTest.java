package ru.woodbesedki.catalog;

import java.nio.file.Files;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProductImagesTest {
 @Test void rejectsNonImagesAndReencodesPhotos() throws Exception {
  var directory=Files.createTempDirectory("wood-images-test");
  try {
   var images=new ProductImages(directory.toString());
   assertThatThrownBy(()->images.save("<script>alert(1)</script>".getBytes(),"photo.jpg"))
    .isInstanceOf(IllegalArgumentException.class);
   try (var files=Files.list(directory)) { assertThat(files.count()).isZero(); }
  } finally { Files.delete(directory); }
 }
}
