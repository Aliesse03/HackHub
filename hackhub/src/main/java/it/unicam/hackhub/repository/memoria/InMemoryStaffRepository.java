package it.unicam.hackhub.repository.memoria;

import it.unicam.hackhub.model.MembroStaff;
import it.unicam.hackhub.repository.StaffRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryStaffRepository implements StaffRepository {
    private final Map<Long, MembroStaff> dati = new HashMap<>();
    private long prossimoId = 1;

    @Override
    public MembroStaff save(MembroStaff membro) {
        if (membro.getId() == null) membro.setId(prossimoId++);
        dati.put(membro.getId(), membro);
        return membro;
    }

    @Override
    public Optional<MembroStaff> findById(Long id) { return Optional.ofNullable(dati.get(id)); }

    @Override
    public List<MembroStaff> findAll() { return new ArrayList<>(dati.values()); }
}
