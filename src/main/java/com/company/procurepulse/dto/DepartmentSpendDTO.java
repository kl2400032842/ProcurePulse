package com.company.procurepulse.dto;

import java.math.BigDecimal;

public class DepartmentSpendDTO {
    private String deptCode;
    private String deptName;
    private BigDecimal totalSpend;
    
    public DepartmentSpendDTO(String deptCode, String deptName, BigDecimal totalSpend) {
        this.deptCode = deptCode;
        this.deptName = deptName;
        this.totalSpend = totalSpend;
    }
    
    // Getters and Setters
    public String getDeptCode() { return deptCode; }
    public void setDeptCode(String deptCode) { this.deptCode = deptCode; }
    
    public String getDeptName() { return deptName; }
    public void setDeptName(String deptName) { this.deptName = deptName; }
    
    public BigDecimal getTotalSpend() { return totalSpend; }
    public void setTotalSpend(BigDecimal totalSpend) { this.totalSpend = totalSpend; }
}