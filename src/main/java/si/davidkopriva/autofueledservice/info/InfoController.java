package si.davidkopriva.autofueledservice.info;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/info")
public class InfoController {

  @Value("${spring.application.version}")
  private String version;

  @GetMapping
  public String info() {
    return version;
  }
}
