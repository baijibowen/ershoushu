package com.campus.booktrade.controller;

import com.campus.booktrade.dto.ApiResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/upload")
public class FileUploadController {

    @Value("${upload.path:./static/upload/}")
    private String uploadPath;

    @PostMapping
    public ApiResponse<List<String>> uploadFiles(@RequestParam("files") MultipartFile[] files) throws IOException {
        List<String> urls = new ArrayList<>();
        String absolutePath = new File(uploadPath).getAbsolutePath();
        File uploadDir = new File(absolutePath);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }
        for (MultipartFile file : files) {
            if (!file.isEmpty()) {
                String originalName = file.getOriginalFilename();
                String ext = originalName != null && originalName.contains(".")
                        ? originalName.substring(originalName.lastIndexOf("."))
                        : ".jpg";
                String fileName = UUID.randomUUID().toString() + ext;
                File dest = new File(absolutePath + File.separator + fileName);
                file.transferTo(dest.getAbsoluteFile());
                urls.add("/upload/" + fileName);
            }
        }
        return ApiResponse.success(urls);
    }
}
