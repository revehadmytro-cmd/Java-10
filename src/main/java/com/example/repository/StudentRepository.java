package com.example.repository;

import com.example.model.Student;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.logging.Level;
import java.util.logging.Logger;

public class StudentRepository {

    private static final Logger logger = Logger.getLogger(StudentRepository.class.getName());

    private final Map<Long, Student> storage = new HashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);
    private final ObjectMapper mapper = new ObjectMapper();
    private final File dataFile;

    public StudentRepository(File dataFile) {
        this.dataFile = dataFile;
        loadFromFile();
    }

    public synchronized List<Student> findAll() {
        return new ArrayList<>(storage.values());
    }

    public synchronized Optional<Student> findById(long id) {
        return Optional.ofNullable(storage.get(id));
    }

    public synchronized Student create(Student student) {
        long id = idGenerator.getAndIncrement();
        student.setId(id);
        storage.put(id, student);
        saveToFile();
        logger.info("Created student with id " + id);
        return student;
    }

    public synchronized Optional<Student> update(long id, Student updated) {
        if (!storage.containsKey(id)) {
            return Optional.empty();
        }
        updated.setId(id);
        storage.put(id, updated);
        saveToFile();
        logger.info("Updated student with id " + id);
        return Optional.of(updated);
    }

    public synchronized boolean delete(long id) {
        Student removed = storage.remove(id);
        if (removed != null) {
            saveToFile();
            logger.info("Deleted student with id " + id);
            return true;
        }
        return false;
    }

    private void loadFromFile() {
        if (dataFile == null) return;
        if (!dataFile.exists()) {
            logger.info("Data file not found, starting with empty repository");
            return;
        }
        try {
            java.util.List<Student> list = mapper.readValue(dataFile, new TypeReference<java.util.List<Student>>() {});
            storage.clear();
            long maxId = 0;
            for (Student s : list) {
                storage.put(s.getId(), s);
                if (s.getId() > maxId) {
                    maxId = s.getId();
                }
            }
            idGenerator.set(maxId + 1);
            logger.info("Loaded " + storage.size() + " students from file");
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Failed to load data from file", e);
        }
    }

    private void saveToFile() {
        if (dataFile == null) return;
        try {
            File parent = dataFile.getParentFile();
            if (parent != null) {
                parent.mkdirs();
            }
            mapper.writerWithDefaultPrettyPrinter().writeValue(dataFile, storage.values());
            logger.info("Saved " + storage.size() + " students to file");
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Failed to save data to file", e);
        }
    }
}
