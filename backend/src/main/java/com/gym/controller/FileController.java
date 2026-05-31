package com.gym.controller;

import com.gym.common.BizException;
import com.gym.common.R;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.UUID;

@RestController
@RequestMapping("/upload")
public class FileController {

    @Value("${file.upload-dir}")
    private String uploadDir;

    @Value("${file.access-prefix}")
    private String accessPrefix;

    @PostMapping
    public R<?> upload(@RequestParam("file") MultipartFile file) {
        if (file == null || file.isEmpty()) throw new BizException("文件为空");
        try {
            File dir = new File(uploadDir);
            if (!dir.exists()) dir.mkdirs();
            String orig = file.getOriginalFilename();
            String ext = orig != null && orig.contains(".") ? orig.substring(orig.lastIndexOf('.')) : "";
            String filename = UUID.randomUUID().toString().replace("-", "") + ext;
            File dest = new File(dir, filename);
            file.transferTo(dest);
            return R.ok(accessPrefix + filename);
        } catch (Exception e) {
            throw new BizException("上传失败: " + e.getMessage());
        }
    }
}
