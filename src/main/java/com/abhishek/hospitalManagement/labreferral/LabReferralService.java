package com.abhishek.hospitalManagement.labreferral;

import com.abhishek.hospitalManagement.appointment.Appointment;
import com.abhishek.hospitalManagement.appointment.AppointmentRepository;
import com.abhishek.hospitalManagement.labtest.LabTest;
import com.abhishek.hospitalManagement.labtest.LabTestRepository;
import com.abhishek.hospitalManagement.labreferral.dto.LabReferralRequest;
import com.abhishek.hospitalManagement.labreferral.dto.LabReferralResponse;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LabReferralService {

    private final LabReferralRepository labReferralRepository;
    private final AppointmentRepository appointmentRepository;
    private final LabTestRepository labTestRepository;

    @Transactional
    public LabReferralResponse saveReferrals(LabReferralRequest request) {

        Appointment appointment = appointmentRepository
                .findById(request.getAppointmentId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Appointment not found"));

        // Delete old referrals if re-referring
        labReferralRepository.deleteAll(
            labReferralRepository.findByAppointmentId(
                request.getAppointmentId()));

        List<LabReferral> referrals = request.getLabTests().stream()
                .map(l -> {
                    LabTest labTest = labTestRepository
                            .findById(l.getLabTestId())
                            .orElseThrow(() ->
                                new EntityNotFoundException(
                                    "Lab test not found: " + l.getLabTestId()));

                    return LabReferral.builder()
                            .appointment(appointment)
                            .labTest(labTest)
                            .remarks(l.getRemarks())
                            .build();
                })
                .collect(Collectors.toList());

        labReferralRepository.saveAll(referrals);
        return getReferrals(request.getAppointmentId());
    }

    public LabReferralResponse getReferrals(Long appointmentId) {
        Appointment appointment = appointmentRepository
                .findById(appointmentId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Appointment not found"));

        List<LabReferral> referrals =
                labReferralRepository.findByAppointmentId(appointmentId);

        LabReferralResponse res = new LabReferralResponse();
        res.setAppointmentId(appointmentId);
        res.setPatientName(appointment.getPatient().getFullName());
        res.setLabTests(referrals.stream().map(r -> {
            LabReferralResponse.LabReferralItemResponse ir =
                    new LabReferralResponse.LabReferralItemResponse();
            ir.setId(r.getId());
            ir.setLabTestId(r.getLabTest().getId());
            ir.setLabTestName(r.getLabTest().getName());
            ir.setCategory(r.getLabTest().getCategory());
            ir.setPrice(r.getLabTest().getPrice());
            ir.setRemarks(r.getRemarks());
            ir.setCreatedAt(r.getCreatedAt());
            return ir;
        }).collect(Collectors.toList()));

        return res;
    }
}