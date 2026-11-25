package com.clubmanagement.controller;

import com.clubmanagement.common.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

/**
 * 文件上传控制器
 */
@RestController
@RequestMapping("/api/file")
public class FileUploadController {

    @Value("${file.upload-path}")
    private String uploadPath;

    /**
     * 上传文件
     */
    @PostMapping("/upload")
    public Result<String> upload(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error("请选择文件");
        }
        // 获取原始文件名
        String originalFilename = file.getOriginalFilename();
        // 获取文件后缀
        String suffix = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        // 允许的文件类型
        String[] allowedTypes = {".jpg", ".jpeg", ".png", ".gif", ".bmp", ".pdf", ".doc", ".docx", ".xls", ".xlsx"};
        boolean allowed = false;
        for (String type : allowedTypes) {
            if (type.equalsIgnoreCase(suffix)) {
                allowed = true;
                break;
            }
        }
        if (!allowed) {
            return Result.error("不支持的文件类型");
        }
        // 限制文件大小10MB
        if (file.getSize() > 10 * 1024 * 1024) {
            return Result.error("文件大小不能超过10MB");
        }
        // 生成唯一文件名
        String fileName = UUID.randomUUID().toString().replace("-", "") + suffix;
        // 确保目录存在
        File dir = new File(uploadPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        try {
            File dest = new File(dir, fileName);
            file.transferTo(dest);
            // 返回访问路径
            String url = "/uploads/" + fileName;
            return Result.success(url);
        } catch (IOException e) {
            return Result.error("文件上传失败：" + e.getMessage());
        }
    }

    /**
     * 上传图片
     */
    @PostMapping("/upload/image")
    public Result<String> uploadImage(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error("请选择图片");
        }
        String originalFilename = file.getOriginalFilename();
        String suffix = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String[] allowedTypes = {".jpg", ".jpeg", ".png", ".gif", ".bmp", ".webp"};
        boolean allowed = false;
        for (String type : allowedTypes) {
            if (type.equalsIgnoreCase(suffix)) {
                allowed = true;
                break;
            }
        }
        if (!allowed) {
            return Result.error("请上传图片文件（jpg/png/gif/bmp/webp）");
        }
        if (file.getSize() > 5 * 1024 * 1024) {
            return Result.error("图片大小不能超过5MB");
        }
        String fileName = UUID.randomUUID().toString().replace("-", "") + suffix;
        File dir = new File(uploadPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        try {
            File dest = new File(dir, fileName);
            file.transferTo(dest);
            String url = "/uploads/" + fileName;
            return Result.success(url);
        } catch (IOException e) {
            return Result.error("图片上传失败：" + e.getMessage());
        }
    }
}
