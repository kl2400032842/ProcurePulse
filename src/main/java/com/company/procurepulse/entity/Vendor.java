package com.company.procurepulse.entity;

import javax.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "vendors")
public class Vendor {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "vendor_code", nullable = false, unique = true, length = 20)
    private String vendorCode;
    
    @Column(nullable = false, length = 150)
    private String name;
    
    @Column(length = 20)
    private String gstin;
    
    @Column(length = 120)
    private String email;
    
    @Column(length = 20)
    private String phone;
    
    @Column(nullable = false, length = 20)
    private String status = "ACTIVE";
    
    @Column(name = "created_on", nullable = false)
    private LocalDate createdOn = LocalDate.now();
    
    @Version
    private Long version;
    
    @OneToMany(mappedBy = "vendor", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Invoice> invoices = new ArrayList<>();
    
    // Constructors
    public Vendor() {}
    
    public Vendor(String vendorCode, String name, String gstin, String email, String phone) {
        this.vendorCode = vendorCode;
        this.name = name;
        this.gstin = gstin;
        this.email = email;
        this.phone = phone;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getVendorCode() { return vendorCode; }
    public void setVendorCode(String vendorCode) { this.vendorCode = vendorCode; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getGstin() { return gstin; }
    public void setGstin(String gstin) { this.gstin = gstin; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public LocalDate getCreatedOn() { return createdOn; }
    public void setCreatedOn(LocalDate createdOn) { this.createdOn = createdOn; }
    
    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }
    
    public List<Invoice> getInvoices() { return invoices; }
    public void setInvoices(List<Invoice> invoices) { this.invoices = invoices; }
}