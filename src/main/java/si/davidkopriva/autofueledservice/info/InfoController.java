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
    String rawUser = request.getHeader("Remote-User");
    String rawEmail = request.getHeader("Remote-Email");
    String rawGroups = request.getHeader("Remote-Groups");

    String username = (skipPreAuth || rawUser == null) ? "N/A" : rawUser;
    String email = (skipPreAuth || rawEmail == null) ? "N/A" : rawEmail;
    String groups = (skipPreAuth || rawGroups == null) ? "N/A" : rawGroups;

    return Map.of("username", username, "email", email, "groups", groups);
  }
}
