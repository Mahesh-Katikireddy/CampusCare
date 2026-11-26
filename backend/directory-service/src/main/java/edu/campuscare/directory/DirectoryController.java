package edu.campuscare.directory;
import java.util.*;import jakarta.servlet.http.HttpServletRequest;import jakarta.validation.Valid;import org.springframework.web.bind.annotation.*;import org.springframework.http.HttpStatus;import org.springframework.web.server.ResponseStatusException;
@RestController @RequestMapping("/api") class DirectoryController {
 private final CampusUserRepository users;private final AssetRepository assets;private final TechnicianRepository technicians;
 DirectoryController(CampusUserRepository u,AssetRepository a,TechnicianRepository t){users=u;assets=a;technicians=t;}
 private <T> T require(Optional<T> value){return value.orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Record not found"));}
 @GetMapping("/users") List<CampusUser> users(HttpServletRequest r){if(r.getAttribute("actor")==null)return users.findAll();var actor=AuthService.require(r);return "ADMIN".equals(actor.role())?users.findAll():users.findById(actor.id()).stream().toList();}
 @GetMapping("/users/{id}") CampusUser user(@PathVariable Long id,HttpServletRequest r){if(r.getAttribute("actor")!=null){var a=AuthService.require(r);if(!"ADMIN".equals(a.role())&&!id.equals(a.id()))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Access denied");}return require(users.findById(id));}
 @PostMapping("/users") @ResponseStatus(HttpStatus.CREATED) CampusUser addUser(@Valid @RequestBody CampusUser u,HttpServletRequest r){AuthService.admin(r);u.id=null;return users.save(u);}
 @GetMapping("/assets") List<Asset> assets(){return assets.findAll();}
 @GetMapping("/assets/{id}") Asset asset(@PathVariable Long id){return require(assets.findById(id));}
 @PostMapping("/assets") @ResponseStatus(HttpStatus.CREATED) Asset addAsset(@Valid @RequestBody Asset a,HttpServletRequest r){AuthService.admin(r);a.id=null;return assets.save(a);}
 @GetMapping("/technicians") List<Technician> technicians(HttpServletRequest r){if(r.getAttribute("actor")==null)return technicians.findAll();var a=AuthService.require(r);return "ADMIN".equals(a.role())?technicians.findAll():technicians.findAll().stream().filter(t->"TECHNICIAN".equals(a.role())&&t.id.equals(a.technicianId())).toList();}
 @GetMapping("/technicians/{id}") Technician technician(@PathVariable Long id,HttpServletRequest r){if(r.getAttribute("actor")!=null){var a=AuthService.require(r);if(!"ADMIN".equals(a.role())&&!id.equals(a.technicianId()))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Access denied");}return require(technicians.findById(id));}
 @PostMapping("/technicians") @ResponseStatus(HttpStatus.CREATED) Technician addTech(@Valid @RequestBody Technician t,HttpServletRequest r){AuthService.admin(r);t.id=null;return technicians.save(t);}
 record Availability(boolean available){}
 @PatchMapping("/technicians/{id}") Technician available(@PathVariable Long id,@RequestBody Availability change,HttpServletRequest r){var a=AuthService.require(r);if(!"ADMIN".equals(a.role())&&!id.equals(a.technicianId()))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Access denied");var t=require(technicians.findById(id));t.available=change.available();return technicians.save(t);}
}
