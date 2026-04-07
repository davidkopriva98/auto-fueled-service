package si.davidkopriva.autofueledservice.info;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class InfoController {

  @Value("${spring.application.version}")
  private String version;

  @Value("${security.skip-preauth:false}")
  private boolean skipPreAuth;

  @GetMapping("/info")
  public String info() {
    return version;
  }

  @GetMapping("/me")
  public Map<String, String> getCurrentUser(HttpServletRequest request) {
    System.out.println("Method: " + request.getMethod() + " | User: " + request.getHeader("Remote-User"));
    String username = skipPreAuth ? "N/A" : request.getHeader("Remote-User");
    String email = skipPreAuth ? "N/A" : request.getHeader("Remote-Email");
    String groups = skipPreAuth ? "N/A" : request.getHeader("Remote-Groups");

    return Map.of("username", username, "email", email, "groups", groups);
  }
}
