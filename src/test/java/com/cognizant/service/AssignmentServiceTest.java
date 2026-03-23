package com.cognizant.service;

import com.cognizant.dao.AssignmentDao;
import com.cognizant.model.Assignment;
import com.cognizant.service.impl.SimpleAssignmentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class AssignmentServiceTest {

    private static class FakeAssignmentDao implements AssignmentDao {
        private final Map<Integer, Assignment> store = new HashMap<>();
        private int seq = 1;

        @Override
        public Assignment create(Assignment a) {
            a.setId(seq++);
            store.put(a.getId(), cloneOf(a));
            return cloneOf(a);
        }

        @Override
        public Assignment findById(int id) {
            Assignment a = store.get(id);
            return a == null ? null : cloneOf(a);
        }

        @Override
        public List<Assignment> findAll() {
            return store.values().stream().map(FakeAssignmentDao::cloneOf).toList();
        }

        @Override
        public boolean update(Assignment a) {
            if (!store.containsKey(a.getId())) return false;
            store.put(a.getId(), cloneOf(a));
            return true;
        }

        @Override
        public boolean delete(int id) {
            return store.remove(id) != null;
        }

        @Override
        public List<Assignment> findByCourseId(int courseId) {
            List<Assignment> out = new ArrayList<>();
            for (Assignment a : store.values()) {
                if (a.getCourseId() == courseId) out.add(cloneOf(a));
            }
            return out;
        }

        private static Assignment cloneOf(Assignment a) {
            Assignment x = new Assignment();
            x.setId(a.getId());
            x.setCourseId(a.getCourseId());
            x.setTitle(a.getTitle());
            x.setDueDate(a.getDueDate());
            x.setMaxScore(a.getMaxScore());
            x.setCreatedAt(a.getCreatedAt());
            return x;
        }
    }

    private AssignmentService service;

    @BeforeEach
    void setup() {
        service = new SimpleAssignmentService(new FakeAssignmentDao());
    }

    @Test
    void add_get_list_update_delete_flow() {
        Assignment a = new Assignment(10, "HW1", "2026-03-31", 100);
        Assignment saved = service.add(a);
        assertTrue(saved.getId() > 0);

        Assignment byId = service.get(saved.getId());
        assertEquals("HW1", byId.getTitle());

        assertEquals(1, service.list().size());

        byId.setTitle("Homework 1");
        assertTrue(service.update(byId));
        assertEquals("Homework 1", service.get(byId.getId()).getTitle());

        List<Assignment> byCourse = service.listByCourseId(10);
        assertEquals(1, byCourse.size());

        assertTrue(service.delete(byId.getId()));
        assertNull(service.get(byId.getId()));
        assertEquals(0, service.list().size());
    }
}