package edu.campuscare.ticket;
import org.springframework.data.jpa.repository.*;import jakarta.persistence.LockModeType;
public interface TicketRepository extends JpaRepository<Ticket,Long>{ long countByTechnicianIdAndStatusNotIn(Long id,java.util.Collection<String> statuses); }
