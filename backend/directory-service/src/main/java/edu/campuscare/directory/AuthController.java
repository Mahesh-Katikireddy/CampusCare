package edu.campuscare.directory;
import jakarta.servlet.http.HttpServletRequest;import jakarta.validation.Valid;import org.springframework.web.bind.annotation.*;import org.springframework.http.HttpStatus;
@RestController @RequestMapping("/api/auth") class AuthController {
 private final AuthService auth;AuthController(AuthService a){auth=a;}
 @PostMapping("/register") @ResponseStatus(HttpStatus.CREATED) AuthService.Login register(@Valid @RequestBody AuthService.Register r){return auth.register(r);}
 @PostMapping("/login") AuthService.Login login(@Valid @RequestBody AuthService.Credentials c){return auth.login(c);}
 @GetMapping("/me") AuthService.Actor me(HttpServletRequest r){return auth.current(r);}
 @PostMapping("/logout") @ResponseStatus(HttpStatus.NO_CONTENT) void logout(HttpServletRequest r){auth.logout(r);}
}
