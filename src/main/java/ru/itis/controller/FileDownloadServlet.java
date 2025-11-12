package ru.itis.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@WebServlet("/files/*")
public class FileDownloadServlet extends HttpServlet {

    private Path uploadDir;

    @Override
    public void init() throws ServletException {
        String userHome = System.getProperty("user.home");
        uploadDir = Paths.get(userHome, "itis_uploads");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String requestedFile = req.getPathInfo();

        if (requestedFile == null || requestedFile.isEmpty() || requestedFile.equals("/")) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        String fileName = requestedFile.substring(1);
        Path filePath = uploadDir.resolve(fileName);

        if (!Files.exists(filePath) || Files.isDirectory(filePath)) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        String mimeType = getServletContext().getMimeType(filePath.toString());
        if (mimeType == null) {
            mimeType = "application/octet-stream";
        }
        resp.setContentType(mimeType);

        Files.copy(filePath, resp.getOutputStream());
    }
}