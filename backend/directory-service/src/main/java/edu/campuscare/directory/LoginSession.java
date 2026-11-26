package edu.campuscare.directory;
import jakarta.persistence.*;import java.time.Instant;import org.springframework.data.jpa.repository.JpaRepository;
@Entity class LoginSession {@Id @Column(length=64) public String tokenHash;public Long userId;public Instant expiresAt;}
interface LoginSessionRepository extends JpaRepository<LoginSession,String>{}
