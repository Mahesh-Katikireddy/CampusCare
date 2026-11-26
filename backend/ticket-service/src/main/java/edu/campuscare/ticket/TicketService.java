package edu.campuscare.ticket;
import java.util.*;import java.time.Instant;import org.springframework.stereotype.Service;import org.springframework.transaction.annotation.Transactional;import org.springframework.http.HttpStatus;import org.springframework.web.server.ResponseStatusException;import jakarta.validation.constraints.*;
@Service class TicketService {
 private final TicketRepository tickets;private final DirectoryClient directory;private final AssignmentLockRepository lock;
 TicketService(TicketRepository t,DirectoryClient d,AssignmentLockRepository l){tickets=t;directory=d;lock=l;}
 record Create(@NotBlank @Size(max=140) String title,@NotBlank @Size(max=3000) String description,Long assetId,Long reporterId,@Min(1) @Max(5) int severity,@Min(1) @Max(100000) int affectedUsers,@NotBlank @Size(max=240) String location,@Pattern(regexp="Electrical|Plumbing|IT & Network|Civil|Housekeeping") String category,@Min(1) @Max(5) Integer importance){}
 record Verification(@NotNull Boolean approved,@Size(max=3000) String note){}
 record Update(@NotBlank @Pattern(regexp="OPEN|ASSIGNED|IN_PROGRESS|RESOLVED|CLOSED") String status,Long technicianId,@Size(max=3000) String resolution){}
 static final Map<String,List<String>> TRANSITIONS=Map.of("OPEN",List.of("ASSIGNED"),"ASSIGNED",List.of("IN_PROGRESS"),"IN_PROGRESS",List.of("RESOLVED"),"RESOLVED",List.of("CLOSED","IN_PROGRESS"),"CLOSED",List.of());
 static ResponseStatusException bad(String s){return new ResponseStatusException(HttpStatus.BAD_REQUEST,s);}
 Ticket get(Long id){return tickets.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Ticket not found"));}
 @Transactional public Ticket create(Create c){
 directory.user(c.reporterId());
 String category=c.category();Integer importance=c.importance();
 if(c.assetId()!=null){var a=directory.asset(c.assetId());category=a.category();importance=a.importance();}
 if(category==null||category.isBlank()||importance==null)throw bad("Service category and facility importance are required when no asset is linked");
 final String serviceCategory=category;final int facilityImportance=importance;
 var techs=directory.technicians();lock.acquire();
 var tech=techs.stream().filter(t->t.available()&&t.specialty().equals(serviceCategory)).min(Comparator.<DirectoryClient.Tech>comparingLong(t->tickets.countByTechnicianIdAndStatusNotIn(t.id(),List.of("RESOLVED","CLOSED"))).thenComparing(DirectoryClient.Tech::name));
 var t=new Ticket();t.title=c.title().trim();t.description=c.description().trim();t.assetId=c.assetId();t.reporterId=c.reporterId();t.category=serviceCategory;t.location=c.location().trim();t.importance=facilityImportance;t.severity=c.severity();t.affectedUsers=c.affectedUsers();var p=PriorityEngine.calculate(t.severity,t.affectedUsers,facilityImportance);t.score=p.score();t.priority=p.priority();t.technicianId=tech.map(DirectoryClient.Tech::id).orElse(null);t.status=tech.isPresent()?"ASSIGNED":"OPEN";t.createdAt=Instant.now();t.updatedAt=t.createdAt;t.history.add(new Ticket.Event(tech.map(x->"Request submitted and assigned to "+x.name()).orElse("Request submitted · awaiting an available technician")));return tickets.save(t);
 }
 @Transactional public Ticket update(Long id,Update c,SessionAccess.Actor actor){lock.acquire();var t=get(id);
 boolean technician="TECHNICIAN".equals(actor.role())&&actor.technicianId()!=null&&Objects.equals(actor.technicianId(),t.technicianId);
 boolean admin="ADMIN".equals(actor.role());
 if(!technician&&!admin)throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Only the assigned technician can update the repair");
 if("CLOSED".equals(c.status()))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Only the reporter can verify and close this request");
 if("RESOLVED".equals(t.status))throw bad("This repair is waiting for reporter verification");
 if(technician&&(!Objects.equals(c.technicianId(),t.technicianId)||!Set.of("IN_PROGRESS","RESOLVED").contains(c.status())))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"You may only start or resolve your assigned request");
if(t.status.equals("CLOSED"))throw bad("Closed tickets cannot be edited");
 if(!c.status().equals(t.status)&&!TRANSITIONS.get(t.status).contains(c.status()))throw bad("Invalid status transition");
 if(!"OPEN".equals(c.status())&&c.technicianId()==null)throw bad("A technician is required");
 if("OPEN".equals(c.status())&&c.technicianId()!=null)throw bad("Set status to ASSIGNED when assigning an open request");
 if(c.technicianId()!=null&&!Objects.equals(c.technicianId(),t.technicianId)){var tech=directory.technicians().stream().filter(x->x.id().equals(c.technicianId())).findFirst().orElseThrow(()->bad("Unknown technician"));if(!tech.available()||!tech.specialty().equals(t.category))throw bad("Technician must be available with a matching specialty");}
 if("RESOLVED".equals(c.status())&&(c.resolution()==null||c.resolution().isBlank()))throw bad("A resolution note is required");
 if("RESOLVED".equals(c.status())&&!"RESOLVED".equals(t.status))t.resolvedAt=Instant.now();if("IN_PROGRESS".equals(c.status()))t.resolvedAt=null;
 t.status=c.status();t.technicianId=c.technicianId();t.resolution=c.resolution()==null?"":c.resolution().trim();t.updatedAt=Instant.now();t.history.add(new Ticket.Event("Updated by "+actor.name()+" · Status: "+t.status+" · technician "+(t.technicianId==null?"unassigned":t.technicianId)+(t.resolution.isBlank()?"":" · "+t.resolution)));return tickets.save(t);
 }
 @Transactional public Ticket verify(Long id,Verification v,SessionAccess.Actor actor){lock.acquire();var t=get(id);if(!Objects.equals(t.reporterId,actor.id())||"TECHNICIAN".equals(actor.role()))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Only the person who reported this issue can verify it");if(!"RESOLVED".equals(t.status))throw bad("The technician must resolve the request before verification");t.updatedAt=Instant.now();if(v.approved()){t.status="CLOSED";t.verifiedAt=t.updatedAt;t.verifiedBy=actor.id();}else{if(v.note()==null||v.note().isBlank())throw bad("Tell the technician what still needs fixing");t.status="IN_PROGRESS";t.resolvedAt=null;t.verifiedAt=null;t.verifiedBy=null;}t.history.add(new Ticket.Event(actor.name()+(v.approved()?" verified the repair and closed the request":" reported that the issue is not fixed")+(v.note()==null||v.note().isBlank()?"":" · "+v.note().trim())));return tickets.save(t);}
}
