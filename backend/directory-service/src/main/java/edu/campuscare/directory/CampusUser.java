package edu.campuscare.directory;
import jakarta.persistence.*;import jakarta.validation.constraints.*;
@Entity @Table(name="campus_users") public class CampusUser { @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id; @NotBlank @Size(max=140) public String name; @NotBlank @Email @Column(unique=true) @Size(max=160) public String email; @NotBlank @Pattern(regexp="ADMIN|STUDENT|STAFF|TECHNICIAN") public String role; @com.fasterxml.jackson.annotation.JsonIgnore @Column(length=100) public String passwordHash; public Long technicianId; }
