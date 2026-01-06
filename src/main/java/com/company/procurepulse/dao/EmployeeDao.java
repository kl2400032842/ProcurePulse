package com.company.procurepulse.dao;

import com.company.procurepulse.entity.Employee;
import org.hibernate.Session;
import org.hibernate.query.Query;
import com.company.procurepulse.config.*;

public class EmployeeDao {
    
    public Employee findByEmpCode(String empCode) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM Employee e WHERE e.empCode = :empCode";
            Query<Employee> query = session.createQuery(hql, Employee.class);
            query.setParameter("empCode", empCode);
            return query.uniqueResult();
        }
    }
}