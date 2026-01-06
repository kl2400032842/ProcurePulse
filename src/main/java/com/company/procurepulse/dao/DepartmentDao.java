package com.company.procurepulse.dao;

import com.company.procurepulse.entity.Department;
import org.hibernate.Session;
import org.hibernate.query.Query;
import com.company.procurepulse.config.*;
public class DepartmentDao {
    
    public Department findByDeptCode(String deptCode) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM Department d WHERE d.deptCode = :deptCode";
            Query<Department> query = session.createQuery(hql, Department.class);
            query.setParameter("deptCode", deptCode);
            return query.uniqueResult();
        }
    }
}