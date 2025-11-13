import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.ClassPathResource;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public class GyuanApiRewriteFilter extends OncePerRequestFilter {
  private final Map<String, String> mapping = new HashMap<>();
  private final boolean enabled;

  public GyuanApiRewriteFilter() {
    this.enabled = Boolean.parseBoolean(Optional.ofNullable(System.getenv("GYUAN_API_REWRITE_ENABLED")).orElse("true"));
    loadMapping();
  }

  private void loadMapping() {
    try {
      ClassPathResource res = new ClassPathResource("gyuan-api-mapping/mapping.json");
      try (InputStream in = res.getInputStream()) {
        String json = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        Map<?, ?> m = new ObjectMapper().readValue(json, Map.class);
        for (Map.Entry<?, ?> e : m.entrySet()) {
          mapping.put(String.valueOf(e.getKey()), String.valueOf(e.getValue()));
        }
      }
    } catch (Exception e) {
    }
  }

  @Override
  protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
    if (!enabled) {
      filterChain.doFilter(request, response);
      return;
    }
    String method = request.getMethod().toUpperCase(Locale.ROOT);
    String uri = request.getRequestURI();
    String key = method + " " + uri;
    String target = mapping.get(key);
    if (target != null) {
      String path = target;
      String qs = request.getQueryString();
      if (qs != null && !qs.isEmpty()) {
        path = path + "?" + qs;
      }
      RequestDispatcher dispatcher = request.getRequestDispatcher(path);
      dispatcher.forward(request, response);
      return;
    }
    filterChain.doFilter(request, response);
  }
}
