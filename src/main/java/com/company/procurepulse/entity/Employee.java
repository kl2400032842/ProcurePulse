package com.company.procurepulse.entity;

import javax.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "employees")
public class Employee {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "emp_code", nullable = false, unique = true, length = 20)
    private String empCode;
    
    @Column(nullable = false, length = 120)
    private String name;
    
    @Column(nullable = false, unique = true, length = 120)
    private String email;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dept_id", nullable = false)
    private Department department;
    
    @OneToMany(mappedBy = "createdBy", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Invoice> createdInvoices = new ArrayList<>();
    
    @OneToMany(mappedBy = "approvedBy", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Invoice> approvedInvoices = new ArrayList<>();
    
    // Constructors
    public Employee() {}
    
    public Employee(String empCode, String name, String email, Department department) {
        this.empCode = empCode;
        this.name = name;
        this.email = email;
        this.department = department;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getEmpCode() { return empCode; }
    public void setEmpCode(String empCode) { this.empCode = empCode; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public Department getDepartment() { return department; }
    public void setDepartment(Department department) { this.department = department; }
    
    public List<Invoice> getCreatedInvoices() { return createdInvoices; }
    public void setCreatedInvoices(List<Invoice> createdInvoices) { this.createdInvoices = createdInvoices; }
    
    public List<Invoice> getApprovedInvoices() { return approvedInvoices; }
    public void setApprovedInvoices(List<Invoice> approvedInvoices) { this.approvedInvoices = approvedInvoices; }
}