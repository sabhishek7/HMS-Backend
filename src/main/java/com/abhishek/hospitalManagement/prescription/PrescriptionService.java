package com.abhishek.hospitalManagement.prescription;

import com.abhishek.hospitalManagement.appointment.Appointment;
import com.abhishek.hospitalManagement.appointment.AppointmentRepository;
import com.abhishek.hospitalManagement.medicine.Medicine;
import com.abhishek.hospitalManagement.medicine.MedicineRepository;
import com.abhishek.hospitalManagement.prescription.dto.PrescriptionRequest;
import com.abhishek.hospitalManagement.prescription.dto.PrescriptionResponse;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PrescriptionService {

    private final PrescriptionRepository prescriptionRepository;
    private final AppointmentRepository appointmentRepository;
    private final MedicineRepository medicineRepository;

    @Transactional
    public PrescriptionResponse savePrescription(
            PrescriptionRequest request) {

        Appointment appointment = appointmentRepository
                .findById(request.getAppointmentId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Appointment not found"));

        // Delete old items if re-prescribing
        prescriptionRepository.deleteAll(
            prescriptionRepository.findByAppointmentId(
                request.getAppointmentId()));

        List<PrescriptionItem> items = request.getMedicines().stream()
                .map(m -> {
                    Medicine medicine = medicineRepository
                            .findById(m.getMedicineId())
                            .orElseThrow(() ->
                                new EntityNotFoundException(
                                    "Medicine not found: " + m.getMedicineId()));

                    return PrescriptionItem.builder()
                            .appointment(appointment)
                            .medicine(medicine)
                            .quantity(m.getQuantity())
                            .dosage(m.getDosage())
                            .instructions(m.getInstructions())
                            .build();
                })
                .collect(Collectors.toList());

        prescriptionRepository.saveAll(items);
        return getPrescription(request.getAppointmentId());
    }

    public PrescriptionResponse getPrescription(Long appointmentId) {
        Appointment appointment = appointmentRepository
                .findById(appointmentId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Appointment not found"));

        List<PrescriptionItem> items =
                prescriptionRepository.findByAppointmentId(appointmentId);

        PrescriptionResponse res = new PrescriptionResponse();
        res.setAppointmentId(appointmentId);
        res.setPatientName(appointment.getPatient().getFullName());
        res.setDoctorName(appointment.getDoctor().getFullName());
        res.setMedicines(items.stream().map(item -> {
            PrescriptionResponse.PrescriptionItemResponse ir =
                    new PrescriptionResponse.PrescriptionItemResponse();
            ir.setId(item.getId());
            ir.setMedicineId(item.getMedicine().getId());
            ir.setMedicineName(item.getMedicine().getName());
            ir.setUnit(item.getMedicine().getUnit());
            ir.setPrice(item.getMedicine().getPrice());
            ir.setQuantity(item.getQuantity());
            ir.setDosage(item.getDosage());
            ir.setInstructions(item.getInstructions());
            ir.setCreatedAt(item.getCreatedAt());
            return ir;
        }).collect(Collectors.toList()));

        return res;
    }
}