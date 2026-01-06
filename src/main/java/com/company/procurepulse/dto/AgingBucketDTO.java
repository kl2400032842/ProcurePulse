package com.company.procurepulse.dto;

import java.math.BigDecimal;

public class AgingBucketDTO {
    private String bucket;
    private Long count;
    private BigDecimal totalAmount;
    
    public AgingBucketDTO(String bucket, Long count, BigDecimal totalAmount) {
        this.bucket = bucket;
        this.count = count;
        this.totalAmount = totalAmount;
    }
    
    // Getters and Setters
    public String getBucket() { return bucket; }
    public void setBucket(String bucket) { this.bucket = bucket; }
    
    public Long getCount() { return count; }
    public void setCount(Long count) { this.count = count; }
    
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
}