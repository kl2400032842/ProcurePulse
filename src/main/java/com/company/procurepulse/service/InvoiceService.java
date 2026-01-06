package com.company.procurepulse.service;

import com.company.procurepulse.dao.*;
import com.company.procurepulse.entity.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class InvoiceService {
    
    private InvoiceDao invoiceDao = new InvoiceDao();
    private VendorDao vendorDao = new VendorDao();
    private DepartmentDao departmentDao = new DepartmentDao();
    private EmployeeDao employeeDao = new EmployeeDao();
    private AuditLogDao auditLogDao = new AuditLogDao();
    private PaymentDao paymentDao = new PaymentDao();
    
    // UC4: Create Invoice Draft
    public Invoice createInvoiceDraft(String invoiceNo, String vendorCode, 
                                      String deptCode, String empCode,
                                      List<InvoiceLine> lines, String actor) {
        
        // Validate vendor
        Vendor vendor = vendorDao.findByVendorCode(vendorCode);
        if (vendor == null) {
            throw new RuntimeException("Vendor not found: " + vendorCode);
        }
        if (!"ACTIVE".equals(vendor.getStatus())) {
            throw new RuntimeException("Vendor is not active: " + vendorCode);
        }
        
        // Validate department
        Department department = departmentDao.findByDeptCode(deptCode);
        if (department == null) {
            throw new RuntimeException("Department not found: " + deptCode);
        }
        
        // Validate employee
        Employee employee = employeeDao.findByEmpCode(empCode);
        if (employee == null) {
            throw new RuntimeException("Employee not found: " + empCode);
        }
        
        // Calculate totals
        BigDecimal amount = BigDecimal.ZERO;
        for (InvoiceLine line : lines) {
            amount = amount.add(line.getLineTotal());
        }
        BigDecimal taxAmount = amount.multiply(BigDecimal.valueOf(0.18)); // 18% tax
        
        // Create invoice
        Invoice invoice = new Invoice();
        invoice.setInvoiceNo(invoiceNo);
        invoice.setVendor(vendor);
        invoice.setDepartment(department);
        invoice.setCreatedBy(employee);
        invoice.setAmount(amount);
        invoice.setTaxAmount(taxAmount);
        invoice.setInvoiceDate(LocalDate.now());
        invoice.setDueDate(LocalDate.now().plusDays(30));
        invoice.setStatus("DRAFT");
        
        // Add lines
        for (InvoiceLine line : lines) {
            line.setInvoice(invoice);
            invoice.getLines().add(line);
        }
        
        invoiceDao.save(invoice);
        
        // Audit log
        AuditLog auditLog = new AuditLog("Invoice", invoice.getId(), 
                                        "INVOICE_DRAFT_CREATED", actor, 
                                        "Draft created: " + invoiceNo);
        auditLogDao.save(auditLog);
        
        return invoice;
    }
    
    // UC5: Edit Invoice Draft
    public Invoice editInvoiceDraft(String invoiceNo, List<InvoiceLine> newLines, String actor) {
        
        Invoice invoice = invoiceDao.findByInvoiceNo(invoiceNo);
        if (invoice == null) {
            throw new RuntimeException("Invoice not found: " + invoiceNo);
        }
        
        // Check if editable
        if (!"DRAFT".equals(invoice.getStatus())) {
            throw new RuntimeException("Invoice is not in DRAFT status: " + invoice.getStatus());
        }
        
        // Clear existing lines and add new ones
        invoice.getLines().clear();
        
        BigDecimal amount = BigDecimal.ZERO;
        for (InvoiceLine line : newLines) {
            line.setInvoice(invoice);
            invoice.getLines().add(line);
            amount = amount.add(line.getLineTotal());
        }
        
        // Recalculate totals
        invoice.setAmount(amount);
        invoice.setTaxAmount(amount.multiply(BigDecimal.valueOf(0.18)));
        
        invoiceDao.update(invoice);
        
        // Audit log
        AuditLog auditLog = new AuditLog("Invoice", invoice.getId(), 
                                        "INVOICE_DRAFT_UPDATED", actor, 
                                        "Draft updated: " + invoiceNo);
        auditLogDao.save(auditLog);
        
        return invoice;
    }
    
    // UC6: Submit Invoice
    public Invoice submitInvoice(String invoiceNo, String actor) {
        
        Invoice invoice = invoiceDao.findByInvoiceNo(invoiceNo);
        if (invoice == null) {
            throw new RuntimeException("Invoice not found: " + invoiceNo);
        }
        
        // Validate
        if (!"DRAFT".equals(invoice.getStatus())) {
            throw new RuntimeException("Invoice must be in DRAFT status to submit");
        }
        
        if (invoice.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Invoice amount must be greater than zero");
        }
        
        if (!"ACTIVE".equals(invoice.getVendor().getStatus())) {
            throw new RuntimeException("Vendor is not active");
        }
        
        if (invoice.getDueDate() == null) {
            throw new RuntimeException("Due date is required");
        }
        
        // Update status
        invoice.setStatus("SUBMITTED");
        invoice.setSubmittedOn(LocalDateTime.now());
        
        invoiceDao.update(invoice);
        
        // Audit log
        AuditLog auditLog = new AuditLog("Invoice", invoice.getId(), 
                                        "INVOICE_SUBMITTED", actor, 
                                        "Invoice submitted: " + invoiceNo);
        auditLogDao.save(auditLog);
        
        return invoice;
    }
    
    // UC7: Approve/Reject Invoice
    public Invoice approveOrRejectInvoice(String invoiceNo, String decision, 
                                          String reason, String approverEmpCode, 
                                          String actor) {
        
        Invoice invoice = invoiceDao.findByInvoiceNo(invoiceNo);
        if (invoice == null) {
            throw new RuntimeException("Invoice not found: " + invoiceNo);
        }
        
        if (!"SUBMITTED".equals(invoice.getStatus())) {
            throw new RuntimeException("Invoice must be in SUBMITTED status");
        }
        
        Employee approver = employeeDao.findByEmpCode(approverEmpCode);
        if (approver == null) {
            throw new RuntimeException("Approver not found: " + approverEmpCode);
        }
        
        if ("APPROVE".equalsIgnoreCase(decision)) {
            // Check budget availability
            BigDecimal departmentSpend = getDepartmentSpendForYear(
                invoice.getDepartment().getDeptCode(), 
                LocalDate.now().getYear()
            );
            
            BigDecimal budgetRemaining = invoice.getDepartment().getYearlyBudget()
                .subtract(departmentSpend);
            
            if (budgetRemaining.compareTo(invoice.getAmount()) < 0) {
                throw new RuntimeException("Insufficient budget. Remaining: " + 
                                          budgetRemaining + ", Required: " + invoice.getAmount());
            }
            
            // Approve
            invoice.setStatus("APPROVED");
            invoice.setApprovedOn(LocalDateTime.now());
            invoice.setApprovedBy(approver);
            invoice.setRejectReason(null);
            
            // Audit log
            AuditLog auditLog = new AuditLog("Invoice", invoice.getId(), 
                                            "INVOICE_APPROVED", actor, 
                                            "Invoice approved: " + invoiceNo);
            auditLogDao.save(auditLog);
            
        } else if ("REJECT".equalsIgnoreCase(decision)) {
            // Reject
            invoice.setStatus("REJECTED");
            invoice.setRejectReason(reason);
            
            // Audit log
            AuditLog auditLog = new AuditLog("Invoice", invoice.getId(), 
                                            "INVOICE_REJECTED", actor, 
                                            "Invoice rejected: " + reason);
            auditLogDao.save(auditLog);
            
        } else {
            throw new RuntimeException("Invalid decision: " + decision);
        }
        
        invoiceDao.update(invoice);
        return invoice;
    }
    
    // UC8: Record Payment
    public Payment recordPayment(String invoiceNo, BigDecimal paidAmount, 
                                 String mode, String referenceNo, String actor) {
        
        Invoice invoice = invoiceDao.findByInvoiceNo(invoiceNo);
        if (invoice == null) {
            throw new RuntimeException("Invoice not found: " + invoiceNo);
        }
        
        // Validate invoice status
        if (!invoice.getStatus().equals("APPROVED") && 
            !invoice.getStatus().equals("OVERDUE") && 
            !invoice.getStatus().equals("PARTIALLY_PAID")) {
            throw new RuntimeException("Invoice must be APPROVED, OVERDUE, or PARTIALLY_PAID to record payment");
        }
        
        // Create payment
        Payment payment = new Payment();
        payment.setInvoice(invoice);
        payment.setPaidAmount(paidAmount);
        payment.setMode(mode);
        payment.setReferenceNo(referenceNo);
        payment.setPaidOn(LocalDateTime.now());
        
        paymentDao.save(payment);
        
        // Update invoice status
        BigDecimal totalPaid = getTotalPaidForInvoice(invoice.getId());
        BigDecimal totalDue = invoice.getAmount().add(invoice.getTaxAmount());
        
        if (totalPaid.compareTo(totalDue) >= 0) {
            invoice.setStatus("PAID");
        } else {
            invoice.setStatus("PARTIALLY_PAID");
        }
        
        invoiceDao.update(invoice);
        
        // Audit log
        AuditLog auditLog = new AuditLog("Payment", payment.getId(), 
                                        "PAYMENT_RECORDED", actor, 
                                        "Payment of " + paidAmount + " recorded for invoice: " + invoiceNo);
        auditLogDao.save(auditLog);
        
        return payment;
    }
    
    // UC9: Cancel Invoice
    public Invoice cancelInvoice(String invoiceNo, String reason, String actor) {
        
        Invoice invoice = invoiceDao.findByInvoiceNo(invoiceNo);
        if (invoice == null) {
            throw new RuntimeException("Invoice not found: " + invoiceNo);
        }
        
        // Check if invoice can be cancelled
        if ("PAID".equals(invoice.getStatus())) {
            throw new RuntimeException("Cannot cancel a PAID invoice");
        }
        
        if ("CANCELLED".equals(invoice.getStatus())) {
            throw new RuntimeException("Invoice is already cancelled");
        }
        
        // Soft delete by changing status
        invoice.setStatus("CANCELLED");
        invoice.setRejectReason(reason);
        
        invoiceDao.update(invoice);
        
        // Audit log
        AuditLog auditLog = new AuditLog("Invoice", invoice.getId(), 
                                        "INVOICE_CANCELLED", actor, 
                                        "Invoice cancelled: " + reason);
        auditLogDao.save(auditLog);
        
        return invoice;
    }
    
    // Helper method to get department spend
    private BigDecimal getDepartmentSpendForYear(String deptCode, int year) {
        // This would typically call a DAO method
        // For now, return a default value or implement using DashboardDao
        return BigDecimal.ZERO; // Simplified for example
    }
    
    // Helper method to get total paid for an invoice
    private BigDecimal getTotalPaidForInvoice(Long invoiceId) {
        // This would typically call a PaymentDao method
        return BigDecimal.ZERO; // Simplified for example
    }
    
    // Additional useful methods
    
    public List<Invoice> getOverdueInvoices() {
        return invoiceDao.findOverdueInvoices(LocalDate.now());
    }
    
    public List<Invoice> getDraftInvoices() {
        return invoiceDao.findByStatus("DRAFT");
    }
    
    public List<Invoice> getSubmittedInvoices() {
        return invoiceDao.findByStatus("SUBMITTED");
    }
    
    public List<Invoice> getApprovedInvoices() {
        return invoiceDao.findByStatus("APPROVED");
    }
    
    public List<Invoice> getPartialPaidInvoices() {
        return invoiceDao.findPartialPaidInvoices();
    }
    
    public Invoice getInvoiceDetails(String invoiceNo) {
        return invoiceDao.findByInvoiceNo(invoiceNo);
    }
    
    public List<Invoice> getInvoicesByDepartmentAndDate(String deptCode, LocalDate fromDate, LocalDate toDate) {
        return invoiceDao.findByDepartmentAndDateRange(deptCode, fromDate, toDate);
    }
    
    public void markOverdueInvoices() {
        invoiceDao.bulkMarkOverdue(LocalDate.now());
    }
    
    public List<Invoice> getTopInvoicesByAmount(int limit) {
        return invoiceDao.getTopInvoicesByAmount(limit);
    }
}