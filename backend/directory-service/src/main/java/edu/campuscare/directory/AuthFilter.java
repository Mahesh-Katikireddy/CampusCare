package edu.campuscare.directory;
import java.io.IOException;import java.nio.charset.StandardCharsets;import java.security.MessageDigest;import jakarta.servlet.*;import jakarta.servlet.http.*;import org.springframework.stereotype.Component;import org.springframework.web.filter.OncePerRequestFilter;import org.springframework.beans.factory.annotation.Value;import org.springframework.web.server.ResponseStatusException;
@Component class AuthFilter extends OncePerRequestFilter {
 private final AuthService auth;private final String key;AuthFilter(AuthService a,@Value("${auth.service-key:}") String k){auth=a;key=k;}
 protected void doFilterInternal(HttpServletRequest r,HttpServletResponse s,FilterChain chain)throws ServletException,IOException {
 String path=r.getRequestURI();if(!path.startsWith("/api/")||path.equals("/api/auth/login")||path.equals("/api/auth/register")){chain.doFilter(r,s);return;}
 String supplied=r.getHeader("X-Service-Key");boolean internal=!key.isBlank()&&supplied!=null&&MessageDigest.isEqual(key.getBytes(StandardCharsets.UTF_8),supplied.getBytes(StandardCharsets.UTF_8));
 try{if(!(internal&&r.getMethod().equals("GET")&&!path.startsWith("/api/auth/")))r.setAttribute("actor",auth.current(r));chain.doFilter(r,s);}catch(ResponseStatusException e){s.setStatus(e.getStatusCode().value());s.setContentType("application/json");s.getWriter().write("{\"message\":\"Authentication required or session expired\"}");}
 }
}
