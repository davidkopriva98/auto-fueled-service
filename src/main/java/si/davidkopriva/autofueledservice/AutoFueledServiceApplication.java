package si.davidkopriva.autofueledservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class AutoFueledServiceApplication {

  public static void main(String[] args) {
    SpringApplication.run(AutoFueledServiceApplication.class, args);
  }
}
