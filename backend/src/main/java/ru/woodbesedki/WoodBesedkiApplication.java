package ru.woodbesedki;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
@SpringBootApplication @EnableScheduling
public class WoodBesedkiApplication {
  public static void main(String[] args) { SpringApplication.run(WoodBesedkiApplication.class, args); }
}
