package com.company.procurepulse.dao;

import com.company.procurepulse.entity.Payment;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import com.company.procurepulse.config.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class PaymentDao {
    
    public void save(Payment payment) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.save(payment);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw e;
        }
    }
    
    public Payment findById(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Payment.class, id);
        }
    }
    
    public List<Payment> findByInvoiceId(Long invoiceId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM Payment p WHERE p.invoice.id = :invoiceId ORDER BY p.paidOn DESC";
            Query<Payment> query = session.createQuery(hql, Payment.class);
            query.setParameter("invoiceId", invoiceId);
            return query.getResultList();
        }
    }
    
    public BigDecimal getTotalPaidForInvoice(Long invoiceId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "SELECT COALESCE(SUM(p.paidAmount), 0) FROM Payment p WHERE p.invoice.id = :invoiceId";
            Query<BigDecimal> query = session.createQuery(hql, BigDecimal.class);
            query.setParameter("invoiceId", invoiceId);
            return query.uniqueResult();
        }
    }
    
    public List<Payment> findByDateRange(LocalDateTime from, LocalDateTime to) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM Payment p WHERE p.paidOn BETWEEN :from AND :to ORDER BY p.paidOn DESC";
            Query<Payment> query = session.createQuery(hql, Payment.class);
            query.setParameter("from", from);
            query.setParameter("to", to);
            return query.getResultList();
        }
    }
    
    public List<Payment> findByPaymentMode(String mode) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM Payment p WHERE p.mode = :mode ORDER BY p.paidOn DESC";
            Query<Payment> query = session.createQuery(hql, Payment.class);
            query.setParameter("mode", mode);
            return query.getResultList();
        }
    }
}