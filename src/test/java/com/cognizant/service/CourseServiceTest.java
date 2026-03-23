package com.cognizant.service;

import com.cognizant.dao.CourseDao;
import com.cognizant.model.Course;
import com.cognizant.service.impl.SimpleCourseService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class CourseServiceTest {

    private static class FakeCourseDao implements CourseDao {
        private final Map<Integer, Course> store = new HashMap<>();
        private int seq = 1;

        @Override
        public Course create(Course c) {
            c.setId(seq++);
            store.put(c.getId(), cloneOf(c));
            return cloneOf(c);
        }

        @Override
        public Course findById(int id) {
            Course c = store.get(id);
            return c == null ? null : cloneOf(c);
        }

        @Override
        public List<Course> findAll() {
            return store.values().stream().map(FakeCourseDao::cloneOf).toList();
        }

        @Override
        public boolean update(Course c) {
            if (!store.containsKey(c.getId())) return false;
            store.put(c.getId(), cloneOf(c));
            return true;
        }

        @Override
        public boolean delete(int id) {
            return store.remove(id) != null;
        }

        @Override
        public Course findByCode(String code) {
            return store.values().stream()
                    .filter(x -> x.getCode().equals(code))
                    .findFirst().map(FakeCourseDao::cloneOf).orElse(null);
        }

        private static Course cloneOf(Course c) {
            Course x = new Course();
            x.setId(c.getId());
            x.setCode(c.getCode());
            x.setTitle(c.getTitle());
            x.setDescription(c.getDescription());
            x.setCredits(c.getCredits());
            x.setCreatedAt(c.getCreatedAt());
            return x;
        }
    }

    private CourseService service;

    @BeforeEach
    void setup() {
        service = new SimpleCourseService(new FakeCourseDao());
    }

    @Test
    void add_get_list_update_delete_flow() {
        Course c = new Course("CS101", "Intro CS", "Basics", 4);
        Course saved = service.add(c);
        assertTrue(saved.getId() > 0);

        Course byId = service.get(saved.getId());
        assertEquals("CS101", byId.getCode());

        assertEquals(1, service.list().size());

        byId.setTitle("Intro to CS");
        assertTrue(service.update(byId));
        assertEquals("Intro to CS", service.get(byId.getId()).getTitle());

        assertNotNull(service.getByCode("CS101"));

        assertTrue(service.delete(byId.getId()));
        assertNull(service.get(byId.getId()));
        assertEquals(0, service.list().size());
    }
}
