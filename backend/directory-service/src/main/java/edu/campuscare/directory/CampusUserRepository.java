package edu.campuscare.directory;
import org.springframework.data.jpa.repository.JpaRepository;import java.util.Optional;
public interface CampusUserRepository extends JpaRepository<CampusUser,Long>{Optional<CampusUser> findByEmail(String email);boolean existsByEmail(String email);}
