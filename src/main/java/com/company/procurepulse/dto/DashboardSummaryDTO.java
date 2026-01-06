package com.company.procurepulse.dto;

import java.math.BigDecimal;

public class DashboardSummaryDTO {
    private BigDecimal mtdSpend;
    private BigDecimal ytdSpend;
    private BigDecimal overdueAmount;
    private Long overdueCount;
    private Double avgApprovalTime;
    private Long approvedUnpaidCount;
    private BigDecimal approvedUnpaidAmount;
    
    // Getters and Setters
    public BigDecimal getMtdSpend() { return mtdSpend; }
    public void setMtdSpend(BigDecimal mtdSpend) { this.mtdSpend = mtdSpend; }
    
    public BigDecimal getYtdSpend() { return ytdSpend; }
    public void setYtdSpend(BigDecimal ytdSpend) { this.ytdSpend = ytdSpend; }
    
    public BigDecimal getOverdueAmount() { return overdueAmount; }
    public void setOverdueAmount(BigDecimal overdueAmount) { this.overdueAmount = overdueAmount; }
    
    public Long getOverdueCount() { return overdueCount; }
    public void setOverdueCount(Long overdueCount) { this.overdueCount = overdueCount; }
    
    public Double getAvgApprovalTime() { return avgApprovalTime; }
    public void setAvgApprovalTime(Double avgApprovalTime) { this.avgApprovalTime = avgApprovalTime; }
    
    public Long getApprovedUnpaidCount() { return approvedUnpaidCount; }
    public void setApprovedUnpaidCount(Long approvedUnpaidCount) { this.approvedUnpaidCount = approvedUnpaidCount; }
    
    public BigDecimal getApprovedUnpaidAmount() { return approvedUnpaidAmount; }
    public void setApprovedUnpaidAmount(BigDecimal approvedUnpaidAmount) { this.approvedUnpaidAmount = approvedUnpaidAmount; }
}