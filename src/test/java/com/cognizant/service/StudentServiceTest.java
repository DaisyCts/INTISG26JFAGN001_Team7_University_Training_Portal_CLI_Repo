package com.cognizant.service;

import com.cognizant.dao.StudentDao;
import com.cognizant.model.Student;
import com.cognizant.service.impl.SimpleStudentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Plain JUnit tests with a simple in-memory Fake DAO (no DB).
 */
class StudentServiceTest {

    private static class FakeStudentDao implements StudentDao {
        private final Map<Integer, Student> store = new HashMap<>();
        private int seq = 1;

        @Override
        public Student create(Student s) {
            s.setId(seq++);
            // createdAt not used here; set if your service needs it
            store.put(s.getId(), cloneOf(s));
            return cloneOf(s);
        }

        @Override
        public Student findById(int id) {
            Student s = store.get(id);
            return s == null ? null : cloneOf(s);
        }

        @Override
        public List<Student> findAll() {
            return store.values().stream().map(FakeStudentDao::cloneOf).toList();
        }

        @Override
        public boolean update(Student s) {
            if (!store.containsKey(s.getId())) return false;
            store.put(s.getId(), cloneOf(s));
            return true;
        }

        @Override
        public boolean delete(int id) {
            return store.remove(id) != null;
        }

        @Override
        public Student findByEmail(String email) {
            return store.values().stream()
                    .filter(x -> x.getEmail().equals(email))
                    .findFirst().map(FakeStudentDao::cloneOf).orElse(null);
        }

        @Override
        public Student findByEnrollmentNo(String enrollmentNo) {
            return store.values().stream()
                    .filter(x -> x.getEnrollmentNo().equals(enrollmentNo))
                    .findFirst().map(FakeStudentDao::cloneOf).orElse(null);
        }

        private static Student cloneOf(Student s) {
            Student c = new Student();
            c.setId(s.getId());
            c.setFirstName(s.getFirstName());
            c.setLastName(s.getLastName());
            c.setEmail(s.getEmail());
            c.setEnrollmentNo(s.getEnrollmentNo());
            c.setCreatedAt(s.getCreatedAt());
            return c;
        }
    }

    private StudentService service;
    private FakeStudentDao fakeDao;

    @BeforeEach
    void setup() {
        fakeDao = new FakeStudentDao();
        service = new SimpleStudentService(fakeDao);
    }

    @Test
    void add_get_list_update_delete_flow() {
        // add
        Student s = new Student("Rehan", "Sehgal", "rehan@example.com", "STU-001");
        Student saved = service.add(s);
        assertTrue(saved.getId() > 0);

        // get
        Student byId = service.get(saved.getId());
        assertNotNull(byId);
        assertEquals("Rehan", byId.getFirstName());

        // list
        assertEquals(1, service.list().size());

        // update
        byId.setLastName("S.");
        assertTrue(service.update(byId));
        assertEquals("S.", service.get(byId.getId()).getLastName());

        // finders
        assertNotNull(service.getByEmail("rehan@example.com"));
        assertNotNull(service.getByEnrollmentNo("STU-001"));

        // delete
        assertTrue(service.delete(byId.getId()));
        assertNull(service.get(byId.getId()));
        assertEquals(0, service.list().size());
    }
}
