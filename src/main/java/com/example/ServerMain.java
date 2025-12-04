package com.example;

import com.example.repository.StudentRepository;
import com.example.servlet.StudentServlet;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.servlet.ServletContextHandler;

import java.io.File;
import java.util.logging.ConsoleHandler;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ServerMain {

    private static final Logger logger = Logger.getLogger(ServerMain.class.getName());

    public static void main(String[] args) throws Exception {
        configureLogging();

        int port = 8080;
        Server server = new Server(port);

        ServletContextHandler context = new ServletContextHandler(ServletContextHandler.SESSIONS);
        context.setContextPath("/");
        server.setHandler(context);

        File dataFile = new File("data/students_rest.json");
        StudentRepository repository = new StudentRepository(dataFile);
        context.getServletContext().setAttribute("studentRepository", repository);

        context.addServlet(StudentServlet.class, "/students/*");

        try {
            logger.info("Starting Jetty server on http://localhost:" + port + "/students");
            server.start();
            server.join();
        } finally {
            server.stop();
            logger.info("Server stopped");
        }
    }

    private static void configureLogging() {
        Logger root = Logger.getLogger("");
        root.setLevel(Level.INFO);
        for (var h : root.getHandlers()) {
            if (h instanceof ConsoleHandler) {
                h.setLevel(Level.INFO);
            }
        }
    }
}
