package edu.campuscare.directory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
import org.springframework.beans.factory.annotation.Value;
@Configuration class AdminProvisioner {
 @Bean CommandLineRunner provisionAdmins(CampusUserRepository users,AuthService auth,@Value("${ADMIN_1_PASSWORD:}") String first,@Value("${ADMIN_2_PASSWORD:}") String second){return args->{
 provision(users,auth,"Niharika Kadiyam","niharikakadiyam1@gmail.com",first);
 provision(users,auth,"Mahesh Katikireddy","katikireddymahesh2@gmail.com",second);
 };}
 private void provision(CampusUserRepository users,AuthService auth,String name,String email,String password){
 var existing=users.findByEmail(email);if(existing.isPresent()){if(!"ADMIN".equals(existing.get().role))throw new IllegalStateException("Reserved administrator email has a non-admin account");return;}
 if(password.isBlank())return;
 if(password.length()<8||password.length()>64)throw new IllegalStateException("Administrator password must contain 8–64 characters");
 var user=new CampusUser();user.name=name;user.email=email;user.role="ADMIN";user.passwordHash=auth.encodePassword(password);users.save(user);
 }
}
