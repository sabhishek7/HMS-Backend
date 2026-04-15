package com.abhishek.hospitalManagement.billing;

import com.abhishek.hospitalManagement.appointment.Appointment;
import com.abhishek.hospitalManagement.appointment.AppointmentRepository;
import com.abhishek.hospitalManagement.appointment.AppointmentStatus;
import com.abhishek.hospitalManagement.billing.dto.BillResponse;
import com.abhishek.hospitalManagement.doctor.DoctorProfileRepository;
import com.abhishek.hospitalManagement.labreferral.LabReferral;
import com.abhishek.hospitalManagement.labreferral.LabReferralRepository;
import com.abhishek.hospitalManagement.prescription.PrescriptionItem;
import com.abhishek.hospitalManagement.prescription.PrescriptionRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BillService {

    private final BillRepository billRepository;
    private final AppointmentRepository appointmentRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final LabReferralRepository labReferralRepository;
    private final DoctorProfileRepository doctorProfileRepository;

    @Transactional
    public BillResponse generateBill(Long appointmentId) {

        if (billRepository.existsByAppointmentId(appointmentId)) {
            // Return existing bill if already generated
            return toResponse(billRepository
                    .findByAppointmentId(appointmentId).get());
        }

        Appointment appointment = appointmentRepository
                .findById(appointmentId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Appointment not found"));

        List<BillItem> items = new ArrayList<>();
        BigDecimal consultationFee = BigDecimal.ZERO;
        BigDecimal medicineTotal = BigDecimal.ZERO;
        BigDecimal labTestTotal = BigDecimal.ZERO;

        // 1. Consultation Fee from doctor profile
        var doctorProfile = doctorProfileRepository
                .findByUserId(appointment.getDoctor().getId());

        if (doctorProfile.isPresent()) {
            consultationFee = doctorProfile.get().getConsultationFee();
            items.add(BillItem.builder()
                    .itemType(BillItemType.CONSULTATION)
                    .itemName("Consultation - "
                            + appointment.getDoctor().getFullName())
                    .price(consultationFee)
                    .quantity(1)
                    .subtotal(consultationFee)
                    .build());
        }

        // 2. Medicine items from prescription
        List<PrescriptionItem> prescriptions =
                prescriptionRepository.findByAppointmentId(appointmentId);

        for (PrescriptionItem p : prescriptions) {
            BigDecimal subtotal = p.getMedicine().getPrice()
                    .multiply(BigDecimal.valueOf(p.getQuantity()));
            medicineTotal = medicineTotal.add(subtotal);

            items.add(BillItem.builder()
                    .itemType(BillItemType.MEDICINE)
                    .itemName(p.getMedicine().getName())
                    .price(p.getMedicine().getPrice())
                    .quantity(p.getQuantity())
                    .subtotal(subtotal)
                    .build());
        }

        // 3. Lab test items from referrals
        List<LabReferral> referrals =
                labReferralRepository.findByAppointmentId(appointmentId);

        for (LabReferral l : referrals) {
            BigDecimal price = l.getLabTest().getPrice();
            labTestTotal = labTestTotal.add(price);

            items.add(BillItem.builder()
                    .itemType(BillItemType.LAB_TEST)
                    .itemName(l.getLabTest().getName())
                    .price(price)
                    .quantity(1)
                    .subtotal(price)
                    .build());
        }

        BigDecimal totalAmount = consultationFee
                .add(medicineTotal)
                .add(labTestTotal);

        Bill bill = Bill.builder()
                .appointment(appointment)
                .consultationFee(consultationFee)
                .medicineTotal(medicineTotal)
                .labTestTotal(labTestTotal)
                .totalAmount(totalAmount)
                .paymentStatus(PaymentStatus.PENDING)
                .build();

        Bill saved = billRepository.save(bill);

        // Set bill reference on items and save
        items.forEach(item -> item.setBill(saved));
        saved.setItems(items);
        billRepository.save(saved);

        // Mark appointment as COMPLETED
        appointment.setStatus(AppointmentStatus.COMPLETED);
        appointmentRepository.save(appointment);

        return toResponse(saved);
    }

    public BillResponse getBill(Long appointmentId) {
        Bill bill = billRepository.findByAppointmentId(appointmentId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Bill not found for appointment: " + appointmentId));
        return toResponse(bill);
    }

    @Transactional
    public BillResponse markAsPaid(Long appointmentId) {
        Bill bill = billRepository.findByAppointmentId(appointmentId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Bill not found"));
        bill.setPaymentStatus(PaymentStatus.PAID);
        return toResponse(billRepository.save(bill));
    }

    // ── Private Helper ────────────────────────────────

    private BillResponse toResponse(Bill b) {
        BillResponse res = new BillResponse();
        res.setId(b.getId());
        res.setAppointmentId(b.getAppointment().getId());
        res.setPatientName(b.getAppointment().getPatient().getFullName());
        res.setDoctorName(b.getAppointment().getDoctor().getFullName());
        res.setConsultationFee(b.getConsultationFee());
        res.setMedicineTotal(b.getMedicineTotal());
        res.setLabTestTotal(b.getLabTestTotal());
        res.setTotalAmount(b.getTotalAmount());
        res.setPaymentStatus(b.getPaymentStatus());
        res.setCreatedAt(b.getCreatedAt());

        if (b.getItems() != null) {
            res.setItems(b.getItems().stream().map(item -> {
                BillResponse.BillItemResponse ir =
                        new BillResponse.BillItemResponse();
                ir.setId(item.getId());
                ir.setItemType(item.getItemType());
                ir.setItemName(item.getItemName());
                ir.setPrice(item.getPrice());
                ir.setQuantity(item.getQuantity());
                ir.setSubtotal(item.getSubtotal());
                return ir;
            }).collect(Collectors.toList()));
        }

        return res;
    }
}