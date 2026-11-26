package edu.campuscare.ticket;
import jakarta.persistence.*;import java.time.Instant;import java.util.*;
@Entity @Table(name="service_tickets") public class Ticket {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(nullable=false,length=140) public String title;
 @Column(nullable=false,length=3000) public String description;
 @Column(length=240) public String location;public int importance;
 public Long assetId;public Long reporterId;public Long technicianId;public String category;
 public int severity;public int affectedUsers;public int score;public String priority;public String status;
 public Instant verifiedAt;public Long verifiedBy;
 public Instant createdAt;public Instant updatedAt;public Instant resolvedAt;
 @Column(length=3000) public String resolution="";
 @Version public Long version;
 @ElementCollection(fetch=FetchType.EAGER) @OrderColumn(name="event_order") public List<Event> history=new ArrayList<>();
 @Embeddable public static class Event {public Instant at;@Column(length=3500) public String message;public Event(){}public Event(String m){at=Instant.now();message=m;}}
}
