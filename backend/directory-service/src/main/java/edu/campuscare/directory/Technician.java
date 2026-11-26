package edu.campuscare.directory;
import jakarta.persistence.*;import jakarta.validation.constraints.*;
@Entity @Table(name="technicians") public class Technician { @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id; @NotBlank @Size(max=140) public String name; @NotBlank @Email @Column(unique=true) @Size(max=160) public String email; @NotBlank @Pattern(regexp="Electrical|Plumbing|IT & Network|Civil|Housekeeping") public String specialty; public boolean available; }
