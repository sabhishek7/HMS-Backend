package com.abhishek.hospitalManagement.medicine;

import com.abhishek.hospitalManagement.medicine.dto.MedicineRequest;
import com.abhishek.hospitalManagement.medicine.dto.MedicineResponse;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MedicineService {

    private final MedicineRepository medicineRepository;

    @Transactional
    public MedicineResponse addMedicine(MedicineRequest request) {
        if (medicineRepository.existsByNameIgnoreCase(request.getName())) {
            throw new RuntimeException(
                "Medicine already exists: " + request.getName());
        }

        Medicine medicine = Medicine.builder()
                .name(request.getName())
                .genericName(request.getGenericName())
                .category(request.getCategory())
                .unit(request.getUnit())
                .price(request.getPrice())
                .stock(request.getStock())
                .active(true)
                .build();

        return toResponse(medicineRepository.save(medicine));
    }

    public List<MedicineResponse> getAllMedicines() {
        return medicineRepository.findByActiveTrue()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public MedicineResponse getMedicineById(Long id) {
        return toResponse(findById(id));
    }

    public List<MedicineResponse> searchMedicines(String keyword) {
        return medicineRepository.searchByName(keyword)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public MedicineResponse updateMedicine(Long id, MedicineRequest request) {
        Medicine medicine = findById(id);
        medicine.setName(request.getName());
        medicine.setGenericName(request.getGenericName());
        medicine.setCategory(request.getCategory());
        medicine.setUnit(request.getUnit());
        medicine.setPrice(request.getPrice());
        medicine.setStock(request.getStock());
        return toResponse(medicineRepository.save(medicine));
    }

    @Transactional
    public MedicineResponse deactivateMedicine(Long id) {
        Medicine medicine = findById(id);
        medicine.setActive(false);
        return toResponse(medicineRepository.save(medicine));
    }

    // ── Private Helpers ───────────────────────────────

    private Medicine findById(Long id) {
        return medicineRepository.findById(id)
                .orElseThrow(() ->
                    new EntityNotFoundException(
                        "Medicine not found with id: " + id));
    }

    private MedicineResponse toResponse(Medicine m) {
        MedicineResponse res = new MedicineResponse();
        res.setId(m.getId());
        res.setName(m.getName());
        res.setGenericName(m.getGenericName());
        res.setCategory(m.getCategory());
        res.setUnit(m.getUnit());
        res.setPrice(m.getPrice());
        res.setStock(m.getStock());
        res.setActive(m.isActive());
        res.setCreatedAt(m.getCreatedAt());
        return res;
    }
}