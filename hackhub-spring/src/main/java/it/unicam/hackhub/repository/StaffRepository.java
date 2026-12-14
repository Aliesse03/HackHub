package it.unicam.hackhub.repository;

import it.unicam.hackhub.model.MembroStaff;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StaffRepository extends JpaRepository<MembroStaff, Long> {
    Optional<MembroStaff> findByEmail(String email);
    boolean existsByEmail(String email);
}
