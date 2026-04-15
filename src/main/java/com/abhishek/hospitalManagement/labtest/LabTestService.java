package com.abhishek.hospitalManagement.labtest;

import com.abhishek.hospitalManagement.labtest.dto.LabTestRequest;
import com.abhishek.hospitalManagement.labtest.dto.LabTestResponse;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LabTestService {

    private final LabTestRepository labTestRepository;

    @Transactional
    public LabTestResponse addLabTest(LabTestRequest request) {
        if (labTestRepository.existsByNameIgnoreCase(request.getName())) {
            throw new RuntimeException(
                "Lab test already exists: " + request.getName());
        }

        LabTest labTest = LabTest.builder()
                .name(request.getName())
                .description(request.getDescription())
                .category(request.getCategory())
                .price(request.getPrice())
                .active(true)
                .build();

        return toResponse(labTestRepository.save(labTest));
    }

    public List<LabTestResponse> getAllLabTests() {
        return labTestRepository.findByActiveTrue()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public LabTestResponse getLabTestById(Long id) {
        return toResponse(findById(id));
    }

    public List<LabTestResponse> searchLabTests(String keyword) {
        return labTestRepository.searchByName(keyword)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public List<LabTestResponse> getByCategory(String category) {
        return labTestRepository.findByCategoryAndActiveTrue(category)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public LabTestResponse updateLabTest(Long id, LabTestRequest request) {
        LabTest labTest = findById(id);
        labTest.setName(request.getName());
        labTest.setDescription(request.getDescription());
        labTest.setCategory(request.getCategory());
        labTest.setPrice(request.getPrice());
        return toResponse(labTestRepository.save(labTest));
    }

    @Transactional
    public LabTestResponse deactivateLabTest(Long id) {
        LabTest labTest = findById(id);
        labTest.setActive(false);
        return toResponse(labTestRepository.save(labTest));
    }

    // ── Private Helpers ───────────────────────────────

    private LabTest findById(Long id) {
        return labTestRepository.findById(id)
                .orElseThrow(() ->
                    new EntityNotFoundException(
                        "Lab test not found with id: " + id));
    }

    private LabTestResponse toResponse(LabTest l) {
        LabTestResponse res = new LabTestResponse();
        res.setId(l.getId());
        res.setName(l.getName());
        res.setDescription(l.getDescription());
        res.setCategory(l.getCategory());
        res.setPrice(l.getPrice());
        res.setActive(l.isActive());
        res.setCreatedAt(l.getCreatedAt());
        return res;
    }
}