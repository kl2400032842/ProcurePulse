package com.company.procurepulse.dao;

import com.company.procurepulse.entity.Invoice;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import com.company.procurepulse.config.*;

import java.time.LocalDate;
import java.util.List;

public class InvoiceDao {
    
    public void save(Invoice invoice) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.save(invoice);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw e;
        }
    }
    
    public void update(Invoice invoice) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.update(invoice);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw e;
        }
    }
    
    public Invoice findById(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Invoice.class, id);
        }
    }
    
    public Invoice findByInvoiceNo(String invoiceNo) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM Invoice i WHERE i.invoiceNo = :invoiceNo";
            Query<Invoice> query = session.createQuery(hql, Invoice.class);
            query.setParameter("invoiceNo", invoiceNo);
            return query.uniqueResult();
        }
    }
    
    public List<Invoice> findByDepartmentAndDateRange(String deptCode, LocalDate fromDate, LocalDate toDate) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM Invoice i WHERE i.department.deptCode = :deptCode " +
                        "AND i.invoiceDate BETWEEN :fromDate AND :toDate " +
                        "ORDER BY i.invoiceDate DESC";
            Query<Invoice> query = session.createQuery(hql, Invoice.class);
            query.setParameter("deptCode", deptCode);
            query.setParameter("fromDate", fromDate);
            query.setParameter("toDate", toDate);
            return query.getResultList();
        }
    }
    
    public List<Invoice> findOverdueInvoices(LocalDate today) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM Invoice i WHERE i.dueDate < :today " +
                        "AND i.status NOT IN ('PAID', 'CANCELLED') " +
                        "ORDER BY i.dueDate ASC";
            Query<Invoice> query = session.createQuery(hql, Invoice.class);
            query.setParameter("today", today);
            return query.getResultList();
        }
    }
    
    public List<Invoice> findByStatus(String status) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM Invoice i WHERE i.status = :status ORDER BY i.invoiceDate DESC";
            Query<Invoice> query = session.createQuery(hql, Invoice.class);
            query.setParameter("status", status);
            return query.getResultList();
        }
    }
    
    public List<Invoice> findApprovedInvoicesWithoutPayment() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM Invoice i WHERE i.status = 'APPROVED' " +
                        "AND i.id NOT IN (SELECT p.invoice.id FROM Payment p)";
            Query<Invoice> query = session.createQuery(hql, Invoice.class);
            return query.getResultList();
        }
    }
    
    public List<Invoice> findPartialPaidInvoices() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM Invoice i WHERE i.status = 'PARTIALLY_PAID' ORDER BY i.dueDate";
            Query<Invoice> query = session.createQuery(hql, Invoice.class);
            return query.getResultList();
        }
    }
    
    public List<Invoice> getTopInvoicesByAmount(int limit) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM Invoice i ORDER BY i.amount DESC";
            Query<Invoice> query = session.createQuery(hql, Invoice.class);
            query.setMaxResults(limit);
            return query.getResultList();
        }
    }
    
    public void bulkMarkOverdue(LocalDate today) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            
            String hql = "UPDATE Invoice i SET i.status = 'OVERDUE' " +
                        "WHERE i.dueDate < :today " +
                        "AND i.status NOT IN ('PAID', 'CANCELLED')";
            
            Query<?> query = session.createQuery(hql);
            query.setParameter("today", today);
            int updated = query.executeUpdate();
            
            transaction.commit();
            System.out.println("Marked " + updated + " invoices as overdue.");
            
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw e;
        }
    }
}