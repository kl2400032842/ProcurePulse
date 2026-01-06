package com.company.procurepulse.entity;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "departments")
public class Department {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "dept_code", nullable = false, unique = true, length = 20)
    private String deptCode;
    
    @Column(nullable = false, length = 100)
    private String name;
    
    @Column(name = "yearly_budget", nullable = false, precision = 12, scale = 2)
    private BigDecimal yearlyBudget;
    
    @OneToMany(mappedBy = "department", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Employee> employees = new ArrayList<>();
    
    @OneToMany(mappedBy = "department", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Invoice> invoices = new ArrayList<>();
    
    // Constructors
    public Department() {}
    
    public Department(String deptCode, String name, BigDecimal yearlyBudget) {
        this.deptCode = deptCode;
        this.name = name;
        this.yearlyBudget = yearlyBudget;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getDeptCode() { return deptCode; }
    public void setDeptCode(String deptCode) { this.deptCode = deptCode; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public BigDecimal getYearlyBudget() { return yearlyBudget; }
    public void setYearlyBudget(BigDecimal yearlyBudget) { this.yearlyBudget = yearlyBudget; }
    
    public List<Employee> getEmployees() { return employees; }
    public void setEmployees(List<Employee> employees) { this.employees = employees; }
    
    public List<Invoice> getInvoices() { return invoices; }
    public void setInvoices(List<Invoice> invoices) { this.invoices = invoices; }
}