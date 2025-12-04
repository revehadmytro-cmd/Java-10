package com.example;

import com.example.model.Student;
import com.example.repository.StudentRepository;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class StudentRepositoryTest {

    @Test
    void testCreateAndFind() {
        File tmp = new File("build/tmp/test_students.json");
        tmp.getParentFile().mkdirs();
        StudentRepository repo = new StudentRepository(tmp);

        Student s = new Student(0, "A", "B", "ЧНУ", "Матфак", "+380951111111", "311 Б", 20);
        Student created = repo.create(s);

        assertTrue(created.getId() > 0);

        List<Student> all = repo.findAll();
        assertEquals(1, all.size());

        assertTrue(repo.findById(created.getId()).isPresent());
    }
}
