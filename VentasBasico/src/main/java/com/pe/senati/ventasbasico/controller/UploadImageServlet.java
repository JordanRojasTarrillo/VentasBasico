package com.pe.senati.ventasbasico.controller;

import com.pe.senati.ventasbasico.dao.ProductoDAO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;

@WebServlet("/uploadImage")
@MultipartConfig(fileSizeThreshold = 0, maxFileSize = 5242880, maxRequestSize = 10485760)
public class UploadImageServlet extends HttpServlet {

    private ProductoDAO dao = new ProductoDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String pid = req.getParameter("productId");
        if (pid == null || pid.isBlank()) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "productId missing");
            return;
        }
        Integer id = Integer.valueOf(pid);
        Part filePart = req.getPart("file");
        if (filePart == null || filePart.getSize() == 0) {
            resp.sendRedirect(req.getContextPath() + "/views/productos/lista.xhtml");
            return;
        }

        String submitted = Path.of(filePart.getSubmittedFileName()).getFileName().toString();
        String ext = "";
        int i = submitted.lastIndexOf('.');
        if (i > 0) ext = submitted.substring(i);
        String filename = "prod_" + Instant.now().toEpochMilli() + ext;
        String relDir = "/resources/images/";
        String realDir = req.getServletContext().getRealPath(relDir);
        if (realDir == null) realDir = System.getProperty("java.io.tmpdir");
        File dir = new File(realDir);
        if (!dir.exists()) dir.mkdirs();
        Path target = Path.of(dir.getAbsolutePath(), filename);
        try (InputStream in = filePart.getInputStream()) {
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
        }

        String imagenRuta = relDir + filename;
        try {
            dao.actualizarImagen(id, imagenRuta);
        } catch (Exception ex) {
            // log if available
        }

        resp.sendRedirect(req.getContextPath() + "/views/productos/lista.xhtml");
    }
}
