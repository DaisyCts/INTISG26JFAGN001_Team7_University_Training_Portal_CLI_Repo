package com.cognizant.service;

import com.cognizant.dao.ExamDao;
import com.cognizant.model.Exam;
import com.cognizant.service.impl.SimpleExamService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class ExamServiceTest {

    private static class FakeExamDao implements ExamDao {
        private final Map<Integer, Exam> store = new HashMap<>();
        private int seq = 1;

        @Override
        public Exam create(Exam e) {
            e.setId(seq++);
            store.put(e.getId(), cloneOf(e));
            return cloneOf(e);
        }

        @Override
        public Exam findById(int id) {
            Exam e = store.get(id);
            return e == null ? null : cloneOf(e);
        }

        @Override
        public List<Exam> findAll() {
            return store.values().stream().map(FakeExamDao::cloneOf).toList();
        }

        @Override
        public boolean update(Exam e) {
            if (!store.containsKey(e.getId())) return false;
            store.put(e.getId(), cloneOf(e));
            return true;
        }

        @Override
        public boolean delete(int id) {
            return store.remove(id) != null;
        }

        @Override
        public List<Exam> findByCourseId(int courseId) {
            List<Exam> out = new ArrayList<>();
            for (Exam e : store.values()) {
                if (e.getCourseId() == courseId) out.add(cloneOf(e));
            }
            return out;
        }

        private static Exam cloneOf(Exam e) {
            Exam x = new Exam();
            x.setId(e.getId());
            x.setCourseId(e.getCourseId());
            x.setName(e.getName());
            x.setExamDate(e.getExamDate());
            x.setMaxMarks(e.getMaxMarks());
            x.setCreatedAt(e.getCreatedAt());
            return x;
        }
    }

    private ExamService service;

    @BeforeEach
    void setup() {
        service = new SimpleExamService(new FakeExamDao());
    }

    @Test
    void add_get_list_update_delete_flow() {
        Exam e = new Exam(20, "Midterm", "2026-04-15", 100);
        Exam saved = service.add(e);
        assertTrue(saved.getId() > 0);

        Exam byId = service.get(saved.getId());
        assertEquals("Midterm", byId.getName());

        assertEquals(1, service.list().size());

        byId.setName("Midterm Exam");
        assertTrue(service.update(byId));
        assertEquals("Midterm Exam", service.get(byId.getId()).getName());

        List<Exam> byCourse = service.listByCourseId(20);
        assertEquals(1, byCourse.size());

        assertTrue(service.delete(byId.getId()));
        assertNull(service.get(byId.getId()));
        assertEquals(0, service.list().size());
    }
}