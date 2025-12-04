package com.example.servlet;

import com.example.model.Student;
import com.example.repository.StudentRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

public class StudentServlet extends HttpServlet {

    private static final Logger logger = Logger.getLogger(StudentServlet.class.getName());
    private static final ObjectMapper mapper = new ObjectMapper();

    private StudentRepository repository;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        this.repository = (StudentRepository) config.getServletContext().getAttribute("studentRepository");
        if (this.repository == null) {
            throw new ServletException("StudentRepository not found in servlet context");
        }
        logger.info("StudentServlet initialized");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        logRequest("GET", req);
        String pathInfo = req.getPathInfo();
        resp.setContentType("application/json;charset=UTF-8");

        if (pathInfo == null || "/".equals(pathInfo)) {
            List<Student> all = repository.findAll();
            mapper.writeValue(resp.getOutputStream(), all);
        } else {
            long id = parseId(pathInfo, resp);
            if (id == -1) return;

            Optional<Student> studentOpt = repository.findById(id);
            if (studentOpt.isPresent()) {
                mapper.writeValue(resp.getOutputStream(), studentOpt.get());
            } else {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                mapper.writeValue(resp.getOutputStream(), new ErrorMessage("Student not found"));
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        logRequest("POST", req);
        try {
            Student data = mapper.readValue(req.getInputStream(), Student.class);
            Student created = repository.create(data);
            resp.setStatus(HttpServletResponse.SC_CREATED);
            resp.setContentType("application/json;charset=UTF-8");
            mapper.writeValue(resp.getOutputStream(), created);
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error in POST", e);
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            mapper.writeValue(resp.getOutputStream(), new ErrorMessage("Invalid request: " + e.getMessage()));
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        logRequest("PUT", req);
        String pathInfo = req.getPathInfo();
        long id = parseId(pathInfo, resp);
        if (id == -1) return;

        try {
            Student data = mapper.readValue(req.getInputStream(), Student.class);
            Optional<Student> updated = repository.update(id, data);
            resp.setContentType("application/json;charset=UTF-8");
            if (updated.isPresent()) {
                mapper.writeValue(resp.getOutputStream(), updated.get());
            } else {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                mapper.writeValue(resp.getOutputStream(), new ErrorMessage("Student not found"));
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error in PUT", e);
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            mapper.writeValue(resp.getOutputStream(), new ErrorMessage("Invalid request: " + e.getMessage()));
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        logRequest("DELETE", req);
        String pathInfo = req.getPathInfo();
        long id = parseId(pathInfo, resp);
        if (id == -1) return;

        boolean removed = repository.delete(id);
        resp.setContentType("application/json;charset=UTF-8");
        if (removed) {
            resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
        } else {
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            mapper.writeValue(resp.getOutputStream(), new ErrorMessage("Student not found"));
        }
    }

    private long parseId(String pathInfo, HttpServletResponse resp) throws IOException {
        if (pathInfo == null || pathInfo.length() <= 1) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            mapper.writeValue(resp.getOutputStream(), new ErrorMessage("Missing id in path"));
            return -1;
        }
        try {
            return Long.parseLong(pathInfo.substring(1));
        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            mapper.writeValue(resp.getOutputStream(), new ErrorMessage("Invalid id format"));
            return -1;
        }
    }

    private void logRequest(String method, HttpServletRequest req) {
        logger.info(method + " " + req.getRequestURI() + " from " + req.getRemoteAddr());
    }

    public static class ErrorMessage {
        public String message;

        public ErrorMessage() {
        }

        public ErrorMessage(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }
    }
}
