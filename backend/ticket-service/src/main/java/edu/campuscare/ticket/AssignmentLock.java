package edu.campuscare.ticket;
import jakarta.persistence.*;import org.springframework.data.jpa.repository.*;
@Entity class AssignmentLock {@Id public Long id;public AssignmentLock(){}public AssignmentLock(Long id){this.id=id;}}
interface AssignmentLockRepository extends JpaRepository<AssignmentLock,Long>{ @Lock(LockModeType.PESSIMISTIC_WRITE) @org.springframework.data.jpa.repository.Query("select a from AssignmentLock a where a.id=1") AssignmentLock acquire(); }
