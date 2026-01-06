package com.company.procurepulse.dto;

import java.math.BigDecimal;

public class VendorSpendDTO {
    private String vendorCode;
    private String vendorName;
    private BigDecimal totalSpend;
    
    public VendorSpendDTO(String vendorCode, String vendorName, BigDecimal totalSpend) {
        this.vendorCode = vendorCode;
        this.vendorName = vendorName;
        this.totalSpend = totalSpend;
    }
    
    // Getters and Setters
    public String getVendorCode() { return vendorCode; }
    public void setVendorCode(String vendorCode) { this.vendorCode = vendorCode; }
    
    public String getVendorName() { return vendorName; }
    public void setVendorName(String vendorName) { this.vendorName = vendorName; }
    
    public BigDecimal getTotalSpend() { return totalSpend; }
    public void setTotalSpend(BigDecimal totalSpend) { this.totalSpend = totalSpend; }
}