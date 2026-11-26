package edu.campuscare.ticket;
import org.springframework.context.annotation.*;import org.springframework.boot.CommandLineRunner;
@Configuration class LockSeed {@Bean CommandLineRunner initializeLock(AssignmentLockRepository r){return args->{if(!r.existsById(1L))r.save(new AssignmentLock(1L));};}}
