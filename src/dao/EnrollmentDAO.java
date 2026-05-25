package dao;

import config.JPAUtil;
import models.Enrollment;
import models.Student;
import models.Course;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class EnrollmentDAO {
    
    // عرض جميع التسجيلات
    public List<Enrollment> findAll() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<Enrollment> query = em.createQuery(
                "SELECT e FROM Enrollment e", Enrollment.class);
            return query.getResultList();
        } finally {
            em.close();
        }
    }
    
    // جلب جميع الطلاب
    public List<Student> getAllStudents() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<Student> query = em.createQuery(
                "SELECT s FROM Student s ORDER BY s.name", Student.class);
            return query.getResultList();
        } finally {
            em.close();
        }
    }
    
    // جلب جميع المواد
    public List<Course> getAllCourses() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<Course> query = em.createQuery(
                "SELECT c FROM Course c ORDER BY c.courseName", Course.class);
            return query.getResultList();
        } finally {
            em.close();
        }
    }
    
    // التحقق من التكرار
    public boolean isDuplicate(int studentId, int courseId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Long count = em.createQuery(
                "SELECT COUNT(e) FROM Enrollment e WHERE e.student.studentId = :sid AND e.course.courseId = :cid",
                Long.class)
                .setParameter("sid", studentId)
                .setParameter("cid", courseId)
                .getSingleResult();
            return count > 0;
        } finally {
            em.close();
        }
    }
    
    // إضافة تسجيل جديد
    public boolean insert(int studentId, int courseId, LocalDate date) {
        if (isDuplicate(studentId, courseId)) {
            return false;
        }
        
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        
        try {
            tx.begin();
            
            Student student = em.find(Student.class, studentId);
            Course course = em.find(Course.class, courseId);
            
            if (student == null || course == null) {
                tx.rollback();
                return false;
            }
            
            Enrollment enrollment = new Enrollment(student, course, date);
            em.persist(enrollment);
            
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            e.printStackTrace();
            return false;
        } finally {
            em.close();
        }
    }
    
    // تحديث تسجيل
    public boolean update(int enrollmentId, int studentId, int courseId, LocalDate date) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        
        try {
            tx.begin();
            
            Enrollment enrollment = em.find(Enrollment.class, enrollmentId);
            if (enrollment == null) {
                tx.rollback();
                return false;
            }
            
            Student student = em.find(Student.class, studentId);
            Course course = em.find(Course.class, courseId);
            
            if (student == null || course == null) {
                tx.rollback();
                return false;
            }
            
            enrollment.setStudent(student);
            enrollment.setCourse(course);
            enrollment.setEnrollmentDate(date);
            
            em.merge(enrollment);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            e.printStackTrace();
            return false;
        } finally {
            em.close();
        }
    }
    
    // حذف تسجيل
    public boolean delete(int enrollmentId) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        
        try {
            tx.begin();
            
            Enrollment enrollment = em.find(Enrollment.class, enrollmentId);
            if (enrollment != null) {
                em.remove(enrollment);
            }
            
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            e.printStackTrace();
            return false;
        } finally {
            em.close();
        }
    }
    
    // فئة مساعدة للـ ComboBox
    public static class StudentItem {
        private int id;
        private String name;
        
        public StudentItem(int id, String name) { 
            this.id = id; 
            this.name = name; 
        }
        
        public int getId() { return id; }
        public String getName() { return name; }
        
        @Override 
        public String toString() { return name + " (ID: " + id + ")"; }
    }
    
    public static class CourseItem {
        private int id;
        private String name;
        
        public CourseItem(int id, String name) { 
            this.id = id; 
            this.name = name; 
        }
        
        public int getId() { return id; }
        public String getName() { return name; }
        
        @Override 
        public String toString() { return name + " (ID: " + id + ")"; }
    }
}