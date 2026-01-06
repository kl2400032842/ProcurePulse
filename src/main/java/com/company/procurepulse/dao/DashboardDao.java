package com.company.procurepulse.dao;

import com.company.procurepulse.dto.AgingBucketDTO;
import com.company.procurepulse.dto.DepartmentSpendDTO;
import com.company.procurepulse.dto.VendorSpendDTO;
import com.company.procurepulse.entity.Invoice;
import org.hibernate.Session;
import org.hibernate.query.Query;
import com.company.procurepulse.config.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class DashboardDao {
    
    // R1: Total Spend (Month-to-Date)
    public BigDecimal getTotalSpendMTD(int year, int month) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "SELECT COALESCE(SUM(i.amount), 0) FROM Invoice i " +
                        "WHERE YEAR(i.invoiceDate) = :year " +
                        "AND MONTH(i.invoiceDate) = :month " +
                        "AND i.status IN ('APPROVED', 'PARTIALLY_PAID', 'PAID')";
            Query<BigDecimal> query = session.createQuery(hql, BigDecimal.class);
            query.setParameter("year", year);
            query.setParameter("month", month);
            return query.uniqueResult();
        }
    }
    
    // R2: Total Spend (Year-to-Date)
    public BigDecimal getTotalSpendYTD(int year) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "SELECT COALESCE(SUM(i.amount), 0) FROM Invoice i " +
                        "WHERE YEAR(i.invoiceDate) = :year " +
                        "AND i.status IN ('APPROVED', 'PARTIALLY_PAID', 'PAID')";
            Query<BigDecimal> query = session.createQuery(hql, BigDecimal.class);
            query.setParameter("year", year);
            return query.uniqueResult();
        }
    }
    
    // R3: Spend by Department
    public List<DepartmentSpendDTO> getSpendByDepartment(int year) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "SELECT NEW com.company.procurepulse.dto.DepartmentSpendDTO(" +
                        "i.department.deptCode, i.department.name, SUM(i.amount)) " +
                        "FROM Invoice i " +
                        "WHERE YEAR(i.invoiceDate) = :year " +
                        "AND i.status IN ('APPROVED', 'PARTIALLY_PAID', 'PAID') " +
                        "GROUP BY i.department.deptCode, i.department.name " +
                        "ORDER BY SUM(i.amount) DESC";
            Query<DepartmentSpendDTO> query = session.createQuery(hql, DepartmentSpendDTO.class);
            query.setParameter("year", year);
            return query.getResultList();
        }
    }
    
    // R4: Spend by Vendor
    public List<VendorSpendDTO> getSpendByVendor(int year) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "SELECT NEW com.company.procurepulse.dto.VendorSpendDTO(" +
                        "i.vendor.vendorCode, i.vendor.name, SUM(i.amount)) " +
                        "FROM Invoice i " +
                        "WHERE YEAR(i.invoiceDate) = :year " +
                        "AND i.status IN ('APPROVED', 'PARTIALLY_PAID', 'PAID') " +
                        "GROUP BY i.vendor.vendorCode, i.vendor.name " +
                        "ORDER BY SUM(i.amount) DESC";
            Query<VendorSpendDTO> query = session.createQuery(hql, VendorSpendDTO.class);
            query.setParameter("year", year);
            return query.getResultList();
        }
    }
    
    // R5: Status Distribution
    public List<Object[]> getStatusDistribution() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "SELECT i.status, COUNT(i) FROM Invoice i GROUP BY i.status";
            Query<Object[]> query = session.createQuery(hql, Object[].class);
            return query.getResultList();
        }
    }
    
    // R6: Average Approval Time
    public Double getAverageApprovalTime() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "SELECT AVG(DATEDIFF(i.approvedOn, i.submittedOn)) " +
                        "FROM Invoice i " +
                        "WHERE i.status IN ('APPROVED', 'PAID', 'PARTIALLY_PAID') " +
                        "AND i.submittedOn IS NOT NULL " +
                        "AND i.approvedOn IS NOT NULL";
            Query<Double> query = session.createQuery(hql, Double.class);
            return query.uniqueResult();
        }
    }
    
    // R7: Overdue Amount
    public BigDecimal getOverdueAmount(LocalDate today) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "SELECT COALESCE(SUM(i.amount), 0) FROM Invoice i " +
                        "WHERE i.dueDate < :today " +
                        "AND i.status NOT IN ('PAID', 'CANCELLED')";
            Query<BigDecimal> query = session.createQuery(hql, BigDecimal.class);
            query.setParameter("today", today);
            return query.uniqueResult();
        }
    }
    
    // R8: Overdue Count
    public Long getOverdueCount(LocalDate today) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "SELECT COUNT(i) FROM Invoice i " +
                        "WHERE i.dueDate < :today " +
                        "AND i.status NOT IN ('PAID', 'CANCELLED')";
            Query<Long> query = session.createQuery(hql, Long.class);
            query.setParameter("today", today);
            return query.uniqueResult();
        }
    }
    
    // R9: Aging Buckets Report
    public List<AgingBucketDTO> getAgingBuckets(LocalDate today) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "SELECT NEW com.company.procurepulse.dto.AgingBucketDTO(" +
                        "CASE " +
                        "WHEN i.dueDate >= :today THEN 'NOT_DUE' " +
                        "WHEN i.dueDate >= :d7 THEN '1_7_DAYS' " +
                        "WHEN i.dueDate >= :d30 THEN '8_30_DAYS' " +
                        "ELSE '30_PLUS' " +
                        "END, " +
                        "COUNT(i), " +
                        "SUM(i.amount)) " +
                        "FROM Invoice i " +
                        "WHERE i.status NOT IN ('PAID', 'CANCELLED') " +
                        "GROUP BY " +
                        "CASE " +
                        "WHEN i.dueDate >= :today THEN 'NOT_DUE' " +
                        "WHEN i.dueDate >= :d7 THEN '1_7_DAYS' " +
                        "WHEN i.dueDate >= :d30 THEN '8_30_DAYS' " +
                        "ELSE '30_PLUS' " +
                        "END";
            Query<AgingBucketDTO> query = session.createQuery(hql, AgingBucketDTO.class);
            query.setParameter("today", today);
            query.setParameter("d7", today.minusDays(7));
            query.setParameter("d30", today.minusDays(30));
            return query.getResultList();
        }
    }
    
    // R10: Due Next 7 Days
    public Object[] getDueNext7Days(LocalDate today, LocalDate next7Days) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "SELECT COUNT(i), COALESCE(SUM(i.amount), 0) " +
                        "FROM Invoice i " +
                        "WHERE i.dueDate BETWEEN :today AND :next7Days " +
                        "AND i.status NOT IN ('PAID', 'CANCELLED')";
            Query<Object[]> query = session.createQuery(hql, Object[].class);
            query.setParameter("today", today);
            query.setParameter("next7Days", next7Days);
            return query.uniqueResult();
        }
    }
    
    // R11: Partial Payment Exposure
    public Object[] getPartialPaymentExposure() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "SELECT COUNT(i), COALESCE(SUM(i.amount), 0) " +
                        "FROM Invoice i WHERE i.status = 'PARTIALLY_PAID'";
            Query<Object[]> query = session.createQuery(hql, Object[].class);
            return query.uniqueResult();
        }
    }
    
    // R12: Vendor Rejection Ratio
    public List<Object[]> getVendorRejectionRatio(int minInvoices) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "SELECT i.vendor.vendorCode, i.vendor.name, " +
                        "SUM(CASE WHEN i.status = 'REJECTED' THEN 1 ELSE 0 END), " +
                        "COUNT(i) " +
                        "FROM Invoice i " +
                        "GROUP BY i.vendor.vendorCode, i.vendor.name " +
                        "HAVING COUNT(i) >= :minInvoices " +
                        "ORDER BY (SUM(CASE WHEN i.status = 'REJECTED' THEN 1 ELSE 0 END) * 1.0 / COUNT(i)) DESC";
            Query<Object[]> query = session.createQuery(hql, Object[].class);
            query.setParameter("minInvoices", minInvoices);
            return query.getResultList();
        }
    }
    
    // R13: Budget Utilization
    public List<Object[]> getBudgetUtilization(int year) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "SELECT d.deptCode, d.name, d.yearlyBudget, " +
                        "COALESCE(SUM(i.amount), 0) " +
                        "FROM Department d " +
                        "LEFT JOIN d.invoices i " +
                        "ON YEAR(i.invoiceDate) = :year " +
                        "AND i.status IN ('APPROVED', 'PARTIALLY_PAID', 'PAID') " +
                        "GROUP BY d.deptCode, d.name, d.yearlyBudget " +
                        "ORDER BY (COALESCE(SUM(i.amount), 0) / d.yearlyBudget) DESC";
            Query<Object[]> query = session.createQuery(hql, Object[].class);
            query.setParameter("year", year);
            return query.getResultList();
        }
    }
    
    // R14: Invoice Value Bands
    public List<Object[]> getInvoiceValueBands() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "SELECT " +
                        "CASE " +
                        "WHEN i.amount < 50000 THEN 'LT_50K' " +
                        "WHEN i.amount < 200000 THEN '50K_2L' " +
                        "ELSE 'GT_2L' " +
                        "END, " +
                        "COUNT(i), " +
                        "SUM(i.amount) " +
                        "FROM Invoice i " +
                        "GROUP BY " +
                        "CASE " +
                        "WHEN i.amount < 50000 THEN 'LT_50K' " +
                        "WHEN i.amount < 200000 THEN '50K_2L' " +
                        "ELSE 'GT_2L' " +
                        "END";
            Query<Object[]> query = session.createQuery(hql, Object[].class);
            return query.getResultList();
        }
    }
    
    // R15: Top Invoices for Month
    public List<Invoice> getTopInvoicesForMonth(int year, int month, int limit) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM Invoice i " +
                        "WHERE YEAR(i.invoiceDate) = :year " +
                        "AND MONTH(i.invoiceDate) = :month " +
                        "ORDER BY i.amount DESC";
            Query<Invoice> query = session.createQuery(hql, Invoice.class);
            query.setParameter("year", year);
            query.setParameter("month", month);
            query.setMaxResults(limit);
            return query.getResultList();
        }
    }
    
    // R16: Payment Mode Mix
    public List<Object[]> getPaymentModeMix(int year, int month) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "SELECT p.mode, COUNT(p), SUM(p.paidAmount) " +
                        "FROM Payment p " +
                        "WHERE YEAR(p.paidOn) = :year " +
                        "AND MONTH(p.paidOn) = :month " +
                        "GROUP BY p.mode " +
                        "ORDER BY SUM(p.paidAmount) DESC";
            Query<Object[]> query = session.createQuery(hql, Object[].class);
            query.setParameter("year", year);
            query.setParameter("month", month);
            return query.getResultList();
        }
    }
    
    // R17: Approved but Unpaid
    public Object[] getApprovedButUnpaid() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "SELECT COUNT(i), COALESCE(SUM(i.amount), 0) " +
                        "FROM Invoice i " +
                        "WHERE i.status = 'APPROVED' " +
                        "AND i.id NOT IN (SELECT p.invoice.id FROM Payment p)";
            Query<Object[]> query = session.createQuery(hql, Object[].class);
            return query.uniqueResult();
        }
    }
    
    // R18: Repeat Vendors
    public List<Object[]> getRepeatVendors(int year, int repeatThreshold) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "SELECT i.vendor.vendorCode, i.vendor.name, " +
                        "COUNT(i), SUM(i.amount) " +
                        "FROM Invoice i " +
                        "WHERE YEAR(i.invoiceDate) = :year " +
                        "GROUP BY i.vendor.vendorCode, i.vendor.name " +
                        "HAVING COUNT(i) >= :repeatThreshold " +
                        "ORDER BY SUM(i.amount) DESC";
            Query<Object[]> query = session.createQuery(hql, Object[].class);
            query.setParameter("year", year);
            query.setParameter("repeatThreshold", repeatThreshold);
            return query.getResultList();
        }
    }
    
    // R19: Employee Invoice Creation
    public List<Object[]> getEmployeeInvoiceCreation(int year, int month) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "SELECT i.createdBy.empCode, i.createdBy.name, " +
                        "COUNT(i), SUM(i.amount) " +
                        "FROM Invoice i " +
                        "WHERE YEAR(i.invoiceDate) = :year " +
                        "AND MONTH(i.invoiceDate) = :month " +
                        "GROUP BY i.createdBy.empCode, i.createdBy.name " +
                        "ORDER BY COUNT(i) DESC";
            Query<Object[]> query = session.createQuery(hql, Object[].class);
            query.setParameter("year", year);
            query.setParameter("month", month);
            return query.getResultList();
        }
    }
    
    // R20: Audit Action Frequency
    public List<Object[]> getAuditActionFrequency(LocalDateTime from, LocalDateTime to) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "SELECT a.action, COUNT(a) " +
                        "FROM AuditLog a " +
                        "WHERE a.atTime BETWEEN :from AND :to " +
                        "GROUP BY a.action " +
                        "ORDER BY COUNT(a) DESC";
            Query<Object[]> query = session.createQuery(hql, Object[].class);
            query.setParameter("from", from);
            query.setParameter("to", to);
            return query.getResultList();
        }
    }
}