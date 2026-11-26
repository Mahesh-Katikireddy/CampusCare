package edu.campuscare.directory;
import jakarta.persistence.*;import jakarta.validation.constraints.*;
@Entity @Table(name="campus_assets") public class Asset { @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id; @NotBlank @Size(max=140) public String name; @NotBlank @Size(max=140) public String building; @NotBlank @Size(max=200) public String location; @NotBlank @Pattern(regexp="Electrical|Plumbing|IT & Network|Civil|Housekeeping") public String category; @Min(1) @Max(5) public int importance; }
