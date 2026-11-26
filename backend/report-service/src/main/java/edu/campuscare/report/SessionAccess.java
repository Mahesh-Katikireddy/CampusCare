package edu.campuscare.report;
import java.io.IOException;import java.util.Objects;import java.nio.charset.StandardCharsets;import java.security.MessageDigest;import jakarta.servlet.*;import jakarta.servlet.http.*;import org.springframework.stereotype.Component;import org.springframework.web.filter.OncePerRequestFilter;import org.springframework.beans.factory.annotation.Value;import org.springframework.web.client.*;import org.springframework.http.client.SimpleClientHttpRequestFactory;import org.springframework.web.server.ResponseStatusException;import org.springframework.http.HttpStatus;
@Component class SessionAccess extends OncePerRequestFilter {
 record Actor(Long id,String name,String email,String role,Long technicianId){}
 private final RestClient directory;private final String key;
 SessionAccess(@Value("${directory.url:http://localhost:8081}") String url,@Value("${auth.service-key:}") String key){this.key=key;var f=new SimpleClientHttpRequestFactory();f.setConnectTimeout(3000);f.setReadTimeout(5000);directory=RestClient.builder().baseUrl(url).requestFactory(f).build();}
 protected void doFilterInternal(HttpServletRequest r,HttpServletResponse s,FilterChain chain)throws ServletException,IOException {
 if(!r.getRequestURI().startsWith("/api/")){chain.doFilter(r,s);return;}String k=r.getHeader("X-Service-Key");boolean internal=!key.isBlank()&&k!=null&&MessageDigest.isEqual(key.getBytes(StandardCharsets.UTF_8),k.getBytes(StandardCharsets.UTF_8));
 if(internal&&r.getMethod().equals("GET")){r.setAttribute("internal",true);chain.doFilter(r,s);return;}
 String token=r.getHeader("Authorization");if(token==null||!token.startsWith("Bearer ")){error(s,401,"Please sign in");return;}
 Actor actor;try{actor=directory.get().uri("/api/auth/me").header("Authorization",token).retrieve().body(Actor.class);}catch(HttpClientErrorException e){error(s,401,"Session expired. Please sign in again.");return;}catch(RestClientException e){error(s,503,"Authentication service unavailable");return;}
 if(actor==null){error(s,401,"Please sign in");return;}r.setAttribute("actor",actor);chain.doFilter(r,s);
 }
 static void error(HttpServletResponse r,int status,String message)throws IOException{r.setStatus(status);r.setContentType("application/json");r.getWriter().write("{\"message\":\""+message+"\"}");}
 static Actor actor(HttpServletRequest r){var a=(Actor)r.getAttribute("actor");if(a==null)throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Please sign in");return a;}
 static boolean canRead(Actor a,Long reporter,Long technician){return "ADMIN".equals(a.role())||("TECHNICIAN".equals(a.role())?a.technicianId()!=null&&Objects.equals(a.technicianId(),technician):Objects.equals(a.id(),reporter));}
}
