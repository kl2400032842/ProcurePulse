package com.company.procurepulse.service;

import com.company.procurepulse.dao.DashboardDao;
import com.company.procurepulse.dto.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class DashboardService {
    
    private DashboardDao dashboardDao = new DashboardDao();
    
    public DashboardSummaryDTO getDashboardSummary(int year, int month) {
        DashboardSummaryDTO summary = new DashboardSummaryDTO();
        
        // R1: MTD Spend
        summary.setMtdSpend(dashboardDao.getTotalSpendMTD(year, month));
        
        // R2: YTD Spend
        summary.setYtdSpend(dashboardDao.getTotalSpendYTD(year));
        
        // R7: Overdue Amount
        summary.setOverdueAmount(dashboardDao.getOverdueAmount(LocalDate.now()));
        
        // R8: Overdue Count
        Long overdueCount = dashboardDao.getOverdueCount(LocalDate.now());
        summary.setOverdueCount(overdueCount != null ? overdueCount : 0L);
        
        // R6: Average Approval Time
        Double avgTime = dashboardDao.getAverageApprovalTime();
        summary.setAvgApprovalTime(avgTime != null ? avgTime : 0.0);
        
        // R17: Approved but Unpaid
        Object[] approvedUnpaid = dashboardDao.getApprovedButUnpaid();
        if (approvedUnpaid != null && approvedUnpaid.length >= 2) {
            summary.setApprovedUnpaidCount((Long) approvedUnpaid[0]);
            summary.setApprovedUnpaidAmount((java.math.BigDecimal) approvedUnpaid[1]);
        } else {
            summary.setApprovedUnpaidCount(0L);
            summary.setApprovedUnpaidAmount(java.math.BigDecimal.ZERO);
        }
        
        return summary;
    }
    
    public List<DepartmentSpendDTO> getDepartmentSpendReport(int year) {
        return dashboardDao.getSpendByDepartment(year);
    }
    
    public List<VendorSpendDTO> getVendorSpendReport(int year) {
        return dashboardDao.getSpendByVendor(year);
    }
    
    public List<AgingBucketDTO> getAgingReport() {
        return dashboardDao.getAgingBuckets(LocalDate.now());
    }
    
    public List<Object[]> getStatusDistribution() {
        return dashboardDao.getStatusDistribution();
    }
    
    public void generateMonthlyReport(int year, int month, String actor) {
        // Generate all reports
        DashboardSummaryDTO summary = getDashboardSummary(year, month);
        List<DepartmentSpendDTO> deptSpend = getDepartmentSpendReport(year);
        List<VendorSpendDTO> vendorSpend = getVendorSpendReport(year);
        List<AgingBucketDTO> aging = getAgingReport();
        
        // Export to console (or file in real implementation)
        System.out.println("=== Monthly Report for " + year + "-" + month + " ===");
        System.out.println("MTD Spend: ₹" + summary.getMtdSpend());
        System.out.println("YTD Spend: ₹" + summary.getYtdSpend());
        System.out.println("Overdue Amount: ₹" + summary.getOverdueAmount());
        System.out.println("Overdue Count: " + summary.getOverdueCount());
        System.out.println("Average Approval Time: " + summary.getAvgApprovalTime() + " days");
        System.out.println("Approved but Unpaid: " + summary.getApprovedUnpaidCount() + 
                          " invoices (₹" + summary.getApprovedUnpaidAmount() + ")");
        
        // Display department spend (using the variable to avoid "not used" warning)
        if (!deptSpend.isEmpty()) {
            System.out.println("\n=== Top 3 Departments by Spend ===");
            for (int i = 0; i < Math.min(3, deptSpend.size()); i++) {
                DepartmentSpendDTO dept = deptSpend.get(i);
                System.out.println((i+1) + ". " + dept.getDeptCode() + " - " + 
                                 dept.getDeptName() + ": ₹" + dept.getTotalSpend());
            }
        }
        
        // Display vendor spend
        if (!vendorSpend.isEmpty()) {
            System.out.println("\n=== Top 3 Vendors by Spend ===");
            for (int i = 0; i < Math.min(3, vendorSpend.size()); i++) {
                VendorSpendDTO vendor = vendorSpend.get(i);
                System.out.println((i+1) + ". " + vendor.getVendorCode() + " - " + 
                                 vendor.getVendorName() + ": ₹" + vendor.getTotalSpend());
            }
        }
        
        // Display aging report
        if (!aging.isEmpty()) {
            System.out.println("\n=== Aging Analysis ===");
            for (AgingBucketDTO bucket : aging) {
                System.out.println(bucket.getBucket() + ": " + bucket.getCount() + 
                                " invoices (₹" + bucket.getTotalAmount() + ")");
            }
        }
        
        // Display status distribution
        List<Object[]> statusDist = getStatusDistribution();
        if (!statusDist.isEmpty()) {
            System.out.println("\n=== Invoice Status Distribution ===");
            for (Object[] row : statusDist) {
                System.out.println(row[0] + ": " + row[1] + " invoices");
            }
        }
        
        System.out.println("\n=== Report generated by: " + actor + " at " + 
                         LocalDateTime.now() + " ===");
        
        // In a real implementation, you would save to file/database
        saveReportToFile(year, month, summary, deptSpend, vendorSpend, aging, actor);
        
        // Log audit (would need AuditLogDao)
        // auditLogDao.save(new AuditLog("Dashboard", null, "MONTH_END_EXPORT", 
        //                              actor, "Monthly report generated for " + year + "-" + month));
    }
    
    private void saveReportToFile(int year, int month, DashboardSummaryDTO summary,
                                 List<DepartmentSpendDTO> deptSpend,
                                 List<VendorSpendDTO> vendorSpend,
                                 List<AgingBucketDTO> aging,
                                 String actor) {
        // This is a placeholder for actual file export logic
        // In a real implementation, you would:
        // 1. Write to CSV file
        // 2. Generate PDF
        // 3. Save to database
        
        System.out.println("Report data ready for export:");
        System.out.println("- Summary data prepared");
        System.out.println("- " + deptSpend.size() + " department records");
        System.out.println("- " + vendorSpend.size() + " vendor records");
        System.out.println("- " + aging.size() + " aging buckets");
        
        // Example CSV creation (simplified)
        /*
        try (FileWriter writer = new FileWriter("report_" + year + "_" + month + ".csv")) {
            writer.write("Report Type,Value\n");
            writer.write("MTD Spend," + summary.getMtdSpend() + "\n");
            writer.write("YTD Spend," + summary.getYtdSpend() + "\n");
            writer.write("Overdue Count," + summary.getOverdueCount() + "\n");
            writer.write("Generated By," + actor + "\n");
            writer.write("Generated At," + LocalDateTime.now() + "\n");
        } catch (IOException e) {
            System.out.println("Error saving report to file: " + e.getMessage());
        }
        */
    }
    
    // Additional useful methods
    public void displayDashboardConsole() {
        LocalDate today = LocalDate.now();
        int year = today.getYear();
        int month = today.getMonthValue();
        
        System.out.println("\n=== PROCUREPULSE DASHBOARD ===");
        System.out.println("Date: " + today);
        System.out.println("Period: " + month + "/" + year);
        
        DashboardSummaryDTO summary = getDashboardSummary(year, month);
        
        System.out.println("\n--- FINANCIAL SUMMARY ---");
        System.out.println("MTD Spend:        ₹" + summary.getMtdSpend());
        System.out.println("YTD Spend:        ₹" + summary.getYtdSpend());
        System.out.println("Overdue Amount:   ₹" + summary.getOverdueAmount());
        System.out.println("Overdue Count:    " + summary.getOverdueCount());
        System.out.println("Avg Approval Time:" + summary.getAvgApprovalTime() + " days");
        
        System.out.println("\n--- STATUS OVERVIEW ---");
        List<Object[]> statusDist = getStatusDistribution();
        for (Object[] row : statusDist) {
            System.out.printf("%-15s: %3d invoices\n", row[0], row[1]);
        }
        
        System.out.println("\n--- AGING ANALYSIS ---");
        List<AgingBucketDTO> aging = getAgingReport();
        for (AgingBucketDTO bucket : aging) {
            System.out.printf("%-12s: %2d invoices (₹%10.2f)\n", 
                            bucket.getBucket(), 
                            bucket.getCount(), 
                            bucket.getTotalAmount());
        }
        
        // Show due in next 7 days
        LocalDate nextWeek = today.plusDays(7);
        Object[] dueNextWeek = dashboardDao.getDueNext7Days(today, nextWeek);
        if (dueNextWeek != null) {
            System.out.println("\n--- DUE NEXT 7 DAYS ---");
            System.out.println("Invoices Due: " + dueNextWeek[0]);
            System.out.println("Amount Due:   ₹" + dueNextWeek[1]);
        }
        
        System.out.println("\n=================================");
    }
    
    // New method to get payment mode mix
    public void displayPaymentModeMix(int year, int month) {
        List<Object[]> paymentMix = dashboardDao.getPaymentModeMix(year, month);
        
        System.out.println("\n=== PAYMENT MODE MIX (" + month + "/" + year + ") ===");
        System.out.println("Mode\t\tCount\tTotal Amount");
        System.out.println("---------------------------------");
        
        for (Object[] row : paymentMix) {
            System.out.printf("%-10s\t%5d\t₹%10.2f\n", 
                            row[0], row[1], row[2]);
        }
    }
    
    // New method to get top invoices
    public void displayTopInvoices(int year, int month, int limit) {
        List<com.company.procurepulse.entity.Invoice> topInvoices = 
            dashboardDao.getTopInvoicesForMonth(year, month, limit);
        
        System.out.println("\n=== TOP " + limit + " INVOICES (" + month + "/" + year + ") ===");
        System.out.println("Invoice No\tVendor\t\tAmount\t\tStatus");
        System.out.println("-------------------------------------------------");
        
        for (com.company.procurepulse.entity.Invoice invoice : topInvoices) {
            System.out.printf("%-12s\t%-12s\t₹%10.2f\t%s\n",
                            invoice.getInvoiceNo(),
                            invoice.getVendor().getName().substring(0, Math.min(12, invoice.getVendor().getName().length())),
                            invoice.getAmount(),
                            invoice.getStatus());
        }
    }
    
    // New method to get vendor rejection ratio
    public void displayVendorRejectionRatio(int minInvoices) {
        List<Object[]> rejectionRatios = dashboardDao.getVendorRejectionRatio(minInvoices);
        
        System.out.println("\n=== VENDOR REJECTION RATIO (min " + minInvoices + " invoices) ===");
        System.out.println("Vendor Code\tVendor Name\tRejected/Total\tRatio");
        System.out.println("--------------------------------------------------------------");
        
        for (Object[] row : rejectionRatios) {
            String vendorCode = (String) row[0];
            String vendorName = (String) row[1];
            Long rejected = (Long) row[2];
            Long total = (Long) row[3];
            double ratio = total > 0 ? (rejected.doubleValue() / total.doubleValue()) * 100 : 0;
            
            System.out.printf("%-12s\t%-20s\t%3d/%3d\t\t%6.2f%%\n",
                            vendorCode, vendorName, rejected, total, ratio);
        }
    }
}