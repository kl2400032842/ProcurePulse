package com.company.procurepulse.service;

import com.company.procurepulse.dao.VendorDao;
import com.company.procurepulse.dao.AuditLogDao;
import com.company.procurepulse.entity.Vendor;
import com.company.procurepulse.entity.AuditLog;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class VendorService {
    
    private VendorDao vendorDao = new VendorDao();
    private AuditLogDao auditLogDao = new AuditLogDao();
    
    // UC1: Vendor Onboarding
    public Vendor createVendor(String vendorCode, String name, String gstin, 
                               String email, String phone, String actor) {
        
        // Validate vendor code uniqueness
        if (vendorDao.vendorCodeExists(vendorCode)) {
            throw new RuntimeException("Vendor code already exists: " + vendorCode);
        }
        
        // Validate GSTIN if provided
        if (gstin != null && !gstin.isEmpty()) {
            if (gstin.length() != 15) {
                throw new RuntimeException("GSTIN must be 15 characters");
            }
            if (vendorDao.gstinExists(gstin)) {
                throw new RuntimeException("GSTIN already registered");
            }
        }
        
        // Validate email format
        if (email != null && !email.isEmpty() && !isValidEmail(email)) {
            throw new RuntimeException("Invalid email format");
        }
        
        // Validate phone format
        if (phone != null && !phone.isEmpty() && !isValidPhone(phone)) {
            throw new RuntimeException("Phone must be 10 digits");
        }
        
        // Create vendor
        Vendor vendor = new Vendor();
        vendor.setVendorCode(vendorCode);
        vendor.setName(name);
        vendor.setGstin(gstin);
        vendor.setEmail(email);
        vendor.setPhone(phone);
        vendor.setStatus("ACTIVE");
        vendor.setCreatedOn(LocalDate.now());
        
        vendorDao.save(vendor);
        
        // Audit log
        AuditLog auditLog = new AuditLog("Vendor", vendor.getId(), 
                                        "VENDOR_CREATED", actor, 
                                        "Vendor onboarded: " + vendorCode);
        auditLogDao.save(auditLog);
        
        System.out.println("✓ Vendor created successfully: " + vendorCode + " - " + name);
        
        return vendor;
    }
    
    // UC2: Vendor Update
    public Vendor updateVendor(String vendorCode, String email, String phone, 
                               String gstin, String actor) {
        
        Vendor vendor = vendorDao.findByVendorCode(vendorCode);
        if (vendor == null) {
            throw new RuntimeException("Vendor not found: " + vendorCode);
        }
        
        // Track changes for audit
        StringBuilder changes = new StringBuilder();
        
        // Update fields with validation
        if (email != null && !email.isEmpty()) {
            if (!isValidEmail(email)) {
                throw new RuntimeException("Invalid email format");
            }
            if (!email.equals(vendor.getEmail())) {
                changes.append("Email changed from ").append(vendor.getEmail())
                      .append(" to ").append(email).append("; ");
                vendor.setEmail(email);
            }
        }
        
        if (phone != null && !phone.isEmpty()) {
            if (!isValidPhone(phone)) {
                throw new RuntimeException("Phone must be 10 digits");
            }
            if (!phone.equals(vendor.getPhone())) {
                changes.append("Phone changed from ").append(vendor.getPhone())
                      .append(" to ").append(phone).append("; ");
                vendor.setPhone(phone);
            }
        }
        
        if (gstin != null && !gstin.isEmpty()) {
            if (gstin.length() != 15) {
                throw new RuntimeException("GSTIN must be 15 characters");
            }
            // Check if GSTIN is already used by another vendor
            Vendor existingWithGstin = findVendorByGstin(gstin);
            if (existingWithGstin != null && !existingWithGstin.getId().equals(vendor.getId())) {
                throw new RuntimeException("GSTIN already registered to another vendor: " + 
                                          existingWithGstin.getVendorCode());
            }
            if (!gstin.equals(vendor.getGstin())) {
                changes.append("GSTIN changed from ").append(vendor.getGstin())
                      .append(" to ").append(gstin).append("; ");
                vendor.setGstin(gstin);
            }
        }
        
        // Only update if there are changes
        if (changes.length() > 0) {
            vendorDao.update(vendor);
            
            // Audit log
            AuditLog auditLog = new AuditLog("Vendor", vendor.getId(), 
                                            "VENDOR_UPDATED", actor, 
                                            "Vendor details updated: " + changes.toString());
            auditLogDao.save(auditLog);
            
            System.out.println("✓ Vendor updated successfully: " + vendorCode);
        } else {
            System.out.println("⚠ No changes detected for vendor: " + vendorCode);
        }
        
        return vendor;
    }
    
    // UC3: Vendor Freeze/Blacklist
    public Vendor updateVendorStatus(String vendorCode, String newStatus, 
                                     String reason, String actor) {
        
        Vendor vendor = vendorDao.findByVendorCode(vendorCode);
        if (vendor == null) {
            throw new RuntimeException("Vendor not found: " + vendorCode);
        }
        
        // Validate status transition
        if (!isValidStatusTransition(vendor.getStatus(), newStatus)) {
            throw new RuntimeException("Invalid status transition from " + 
                                      vendor.getStatus() + " to " + newStatus);
        }
        
        String oldStatus = vendor.getStatus();
        vendor.setStatus(newStatus);
        vendorDao.update(vendor);
        
        // Audit log
        AuditLog auditLog = new AuditLog("Vendor", vendor.getId(), 
                                        "VENDOR_STATUS_CHANGED", actor, 
                                        "Status changed from " + oldStatus + 
                                        " to " + newStatus + ": " + reason);
        auditLogDao.save(auditLog);
        
        System.out.println("✓ Vendor status updated: " + vendorCode + 
                          " [" + oldStatus + " → " + newStatus + "]");
        
        return vendor;
    }
    
    // Additional vendor management methods
    
    public Vendor getVendorByCode(String vendorCode) {
        Vendor vendor = vendorDao.findByVendorCode(vendorCode);
        if (vendor == null) {
            throw new RuntimeException("Vendor not found: " + vendorCode);
        }
        return vendor;
    }
    
    public List<Vendor> getAllActiveVendors() {
        return vendorDao.findByStatus("ACTIVE");
    }
    
    public List<Vendor> getAllVendors() {
        return vendorDao.findAll();
    }
    
    public List<Vendor> searchVendors(String keyword) {
        return vendorDao.searchByNameOrCode(keyword);
    }
    
    public List<Vendor> getVendorsByStatus(String status) {
        return vendorDao.findByStatus(status);
    }
    
    // Helper methods for validation
    
    private boolean isValidEmail(String email) {
        // Simple email validation
        return email != null && email.contains("@") && email.contains(".");
    }
    
    private boolean isValidPhone(String phone) {
        // Phone must be 10 digits
        return phone != null && phone.matches("\\d{10}");
    }
    
    private boolean isValidStatusTransition(String oldStatus, String newStatus) {
        // Define allowed status transitions (Java 8 compatible)
        java.util.Map<String, Set<String>> allowedTransitions = new java.util.HashMap<>();
        
        // Create sets the old-fashioned way for Java 8 compatibility
        Set<String> activeTransitions = new HashSet<>(Arrays.asList("ON_HOLD", "BLACKLISTED"));
        Set<String> onHoldTransitions = new HashSet<>(Arrays.asList("ACTIVE", "BLACKLISTED"));
        Set<String> blacklistedTransitions = new HashSet<>(Arrays.asList("ACTIVE", "ON_HOLD"));
        
        allowedTransitions.put("ACTIVE", activeTransitions);
        allowedTransitions.put("ON_HOLD", onHoldTransitions);
        allowedTransitions.put("BLACKLISTED", blacklistedTransitions);
        
        return allowedTransitions.containsKey(oldStatus) && 
               allowedTransitions.get(oldStatus).contains(newStatus);
    }
    
    private Vendor findVendorByGstin(String gstin) {
        // This would typically be a DAO method
        // For now, search through all vendors
        List<Vendor> allVendors = vendorDao.findAll();
        for (Vendor vendor : allVendors) {
            if (gstin != null && gstin.equals(vendor.getGstin())) {
                return vendor;
            }
        }
        return null;
    }
    
    // Business rule: Check if vendor can receive new invoices
    public boolean canVendorReceiveInvoices(String vendorCode) {
        Vendor vendor = vendorDao.findByVendorCode(vendorCode);
        if (vendor == null) {
            return false;
        }
        return "ACTIVE".equals(vendor.getStatus());
    }
    
    // Business rule: Get vendor performance summary
    public String getVendorSummary(String vendorCode) {
        Vendor vendor = vendorDao.findByVendorCode(vendorCode);
        if (vendor == null) {
            return "❌ Vendor not found: " + vendorCode;
        }
        
        StringBuilder summary = new StringBuilder();
        summary.append("\n=== VENDOR SUMMARY ===\n");
        summary.append("Name:           ").append(vendor.getName()).append("\n");
        summary.append("Vendor Code:    ").append(vendor.getVendorCode()).append("\n");
        summary.append("Status:         ").append(vendor.getStatus()).append("\n");
        summary.append("GSTIN:          ").append(vendor.getGstin() != null ? vendor.getGstin() : "Not provided").append("\n");
        summary.append("Email:          ").append(vendor.getEmail()).append("\n");
        summary.append("Phone:          ").append(vendor.getPhone()).append("\n");
        summary.append("Created On:     ").append(vendor.getCreatedOn()).append("\n");
        summary.append("Can Invoice?    ").append(canVendorReceiveInvoices(vendorCode) ? "✅ YES" : "❌ NO").append("\n");
        summary.append("====================\n");
        
        return summary.toString();
    }
    
    // Display all vendors in a formatted way
    public void displayAllVendors() {
        List<Vendor> vendors = getAllVendors();
        
        System.out.println("\n=== ALL VENDORS ===");
        System.out.println("Total Vendors: " + vendors.size());
        System.out.println("------------------------------------------------------------");
        System.out.println("Code\t\tName\t\t\tStatus\t\tContact");
        System.out.println("------------------------------------------------------------");
        
        for (Vendor vendor : vendors) {
            System.out.printf("%-12s\t%-20s\t%-12s\t%s\n",
                vendor.getVendorCode(),
                vendor.getName().substring(0, Math.min(20, vendor.getName().length())),
                vendor.getStatus(),
                vendor.getEmail() != null ? vendor.getEmail() : vendor.getPhone());
        }
        System.out.println("------------------------------------------------------------");
    }
    
    // Display active vendors
    public void displayActiveVendors() {
        List<Vendor> activeVendors = getAllActiveVendors();
        
        System.out.println("\n=== ACTIVE VENDORS ===");
        System.out.println("Active Vendors: " + activeVendors.size());
        System.out.println("------------------------------------------------------------");
        System.out.println("Code\t\tName\t\t\tContact");
        System.out.println("------------------------------------------------------------");
        
        for (Vendor vendor : activeVendors) {
            System.out.printf("%-12s\t%-20s\t%s\n",
                vendor.getVendorCode(),
                vendor.getName().substring(0, Math.min(20, vendor.getName().length())),
                vendor.getEmail() != null ? vendor.getEmail() : vendor.getPhone());
        }
        System.out.println("------------------------------------------------------------");
    }
}