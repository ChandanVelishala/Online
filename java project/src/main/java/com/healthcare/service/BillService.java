package com.healthcare.service;

import com.healthcare.dto.BillRequest;
import com.healthcare.model.Appointment;
import com.healthcare.model.Bill;
import com.healthcare.model.LabTest;
import com.healthcare.model.Patient;
import com.healthcare.repository.AppointmentRepository;
import com.healthcare.repository.BillRepository;
import com.healthcare.repository.LabTestRepository;
import com.healthcare.repository.PatientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.FileNotFoundException;
import java.time.LocalDate;
import java.util.List;

@Service
public class BillService {

    @Autowired
    private BillRepository billRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private LabTestRepository labTestRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private PdfService pdfService;

    public List<Bill> getBillsByPatient(Long patientId) {
        return billRepository.findByPatientId(patientId);
    }

    public Bill getBillById(Long id) {
        return billRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bill not found"));
    }

    @Transactional
    public Bill generateAppointmentBill(Long appointmentId, BillRequest request) throws FileNotFoundException {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        Patient patient = appointment.getPatient();

        Bill bill = new Bill();
        bill.setPatient(patient);
        bill.setAppointment(appointment);
        bill.setBillType("APPOINTMENT");
        bill.setAmount(request.getAmount());
        bill.setBillDate(LocalDate.now());
        bill.setStatus("PENDING");

        bill = billRepository.save(bill);

        // Generate PDF
        String pdfPath = pdfService.generateBillPdf(bill);
        bill.setPdfPath(pdfPath);

        return billRepository.save(bill);
    }

    @Transactional
    public Bill generateLabBill(Long labTestId, BillRequest request) throws FileNotFoundException {
        LabTest labTest = labTestRepository.findById(labTestId)
                .orElseThrow(() -> new RuntimeException("Lab test not found"));

        Patient patient = labTest.getPatient();

        Bill bill = new Bill();
        bill.setPatient(patient);
        bill.setLabTest(labTest);
        bill.setBillType("LAB");
        bill.setAmount(request.getAmount());
        bill.setBillDate(LocalDate.now());
        bill.setStatus("PENDING");

        bill = billRepository.save(bill);

        // Generate PDF
        String pdfPath = pdfService.generateBillPdf(bill);
        bill.setPdfPath(pdfPath);

        return billRepository.save(bill);
    }

    @Transactional
    public Bill updateBillStatus(Long billId, String status) {
        Bill bill = billRepository.findById(billId)
                .orElseThrow(() -> new RuntimeException("Bill not found"));

        bill.setStatus(status);
        return billRepository.save(bill);
    }
}
