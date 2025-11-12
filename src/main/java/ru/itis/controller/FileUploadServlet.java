package ru.itis.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.util.List;
import java.util.UUID;

@WebServlet("/api/uploadFile")
@MultipartConfig(maxFileSize = 10 * 1024 * 1024)
public class FileUploadServlet extends HttpServlet {

    private Path uploadDir;

    @Override
    public void init() throws ServletException {
        String userHome = System.getProperty("user.home");
        uploadDir = Paths.get(userHome, "itis_uploads");

        try {

            Files.createDirectories(uploadDir);
        } catch (IOException e) {
            throw new ServletException("Не удалось создать директорию для загрузок", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Part filePart = req.getPart("file");
        if (filePart == null || filePart.getSize() == 0) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Файл не выбран");
            return;
        }

        String originalFileName = Paths.get(filePart.getSubmittedFileName()).getFileName().toString();
        String contentType = filePart.getContentType();

        List<String> allowedMime = List.of(
                "application/pdf",
                "image/png",
                "image/jpeg"
        );

        if (!allowedMime.contains(contentType)) {
            resp.sendError(HttpServletResponse.SC_UNSUPPORTED_MEDIA_TYPE, "Неподдерживаемый тип файла");
            return;
        }

        String ext = "";
        int dotIndex = originalFileName.lastIndexOf('.');
        if (dotIndex > 0) {
            ext = originalFileName.substring(dotIndex);
        }

        String storedFileName = UUID.randomUUID() + ext;

        Path filePath = uploadDir.resolve(storedFileName);

        try (InputStream input = filePart.getInputStream()) {
            Files.copy(input, filePath, StandardCopyOption.REPLACE_EXISTING);
        }

        resp.setContentType("application/json; charset=UTF-8");
        resp.getWriter().write("""
        {
          "fileName": "%s",
          "storedFilePath": "%s",
          "mimeType": "%s"
        }
        """.formatted(originalFileName, storedFileName, contentType));
    }
}