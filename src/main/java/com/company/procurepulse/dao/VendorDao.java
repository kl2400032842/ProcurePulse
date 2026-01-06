package com.company.procurepulse.dao;

import com.company.procurepulse.entity.Vendor;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import com.company.procurepulse.config.*;

import java.util.List;

public class VendorDao {
    
    public void save(Vendor vendor) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.save(vendor);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw e;
        }
    }
    
    public void update(Vendor vendor) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.update(vendor);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw e;
        }
    }
    
    public void delete(Long id) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            Vendor vendor = session.get(Vendor.class, id);
            if (vendor != null) {
                session.delete(vendor);
            }
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw e;
        }
    }
    
    public Vendor findById(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Vendor.class, id);
        }
    }
    
    public Vendor findByVendorCode(String vendorCode) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM Vendor v WHERE v.vendorCode = :vendorCode";
            Query<Vendor> query = session.createQuery(hql, Vendor.class);
            query.setParameter("vendorCode", vendorCode);
            return query.uniqueResult();
        }
    }
    
    public List<Vendor> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM Vendor v ORDER BY v.name";
            Query<Vendor> query = session.createQuery(hql, Vendor.class);
            return query.getResultList();
        }
    }
    
    public List<Vendor> findByStatus(String status) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM Vendor v WHERE v.status = :status ORDER BY v.name";
            Query<Vendor> query = session.createQuery(hql, Vendor.class);
            query.setParameter("status", status);
            return query.getResultList();
        }
    }
    
    public List<Vendor> searchByNameOrCode(String keyword) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM Vendor v WHERE LOWER(v.name) LIKE :keyword OR LOWER(v.vendorCode) LIKE :keyword ORDER BY v.name";
            Query<Vendor> query = session.createQuery(hql, Vendor.class);
            query.setParameter("keyword", "%" + keyword.toLowerCase() + "%");
            return query.getResultList();
        }
    }
    
    public boolean vendorCodeExists(String vendorCode) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "SELECT COUNT(v) FROM Vendor v WHERE v.vendorCode = :vendorCode";
            Query<Long> query = session.createQuery(hql, Long.class);
            query.setParameter("vendorCode", vendorCode);
            return query.uniqueResult() > 0;
        }
    }
    
    public boolean gstinExists(String gstin) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "SELECT COUNT(v) FROM Vendor v WHERE v.gstin = :gstin";
            Query<Long> query = session.createQuery(hql, Long.class);
            query.setParameter("gstin", gstin);
            return query.uniqueResult() > 0;
        }
    }
}