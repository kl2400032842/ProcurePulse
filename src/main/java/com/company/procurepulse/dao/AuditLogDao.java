package com.company.procurepulse.dao;

import com.company.procurepulse.entity.AuditLog;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import com.company.procurepulse.config.*;

import java.time.LocalDateTime;
import java.util.List;

public class AuditLogDao {
    
    public void save(AuditLog auditLog) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.save(auditLog);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw e;
        }
    }
    
    public List<AuditLog> findByEntityAndId(String entityName, Long entityId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM AuditLog a WHERE a.entityName = :entityName AND a.entityId = :entityId ORDER BY a.atTime DESC";
            Query<AuditLog> query = session.createQuery(hql, AuditLog.class);
            query.setParameter("entityName", entityName);
            query.setParameter("entityId", entityId);
            return query.getResultList();
        }
    }
    
    public List<AuditLog> findByDateRange(LocalDateTime from, LocalDateTime to) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM AuditLog a WHERE a.atTime BETWEEN :from AND :to ORDER BY a.atTime DESC";
            Query<AuditLog> query = session.createQuery(hql, AuditLog.class);
            query.setParameter("from", from);
            query.setParameter("to", to);
            return query.getResultList();
        }
    }
    
    public void deleteOldLogs(LocalDateTime cutoff) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            
            String hql = "DELETE FROM AuditLog a WHERE a.atTime < :cutoff";
            Query<?> query = session.createQuery(hql);
            query.setParameter("cutoff", cutoff);
            int deleted = query.executeUpdate();
            
            transaction.commit();
            System.out.println("Deleted " + deleted + " old audit logs");
            
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw e;
        }
    }
}