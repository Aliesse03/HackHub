package it.unicam.hackhub.repository;

import it.unicam.hackhub.model.MembroStaff;

import java.util.List;
import java.util.Optional;

public interface StaffRepository {
    MembroStaff save(MembroStaff membro);
    Optional<MembroStaff> findById(Long id);
    List<MembroStaff> findAll();
}
