package com.ruangong234.mall.until;

import com.ruangong234.mall.common.ResponseResult;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

public class Upload {
// 上传文件的保存路径
    private final String FILE_UPLOAD_PATH = "D:\\zhuomian\\软件工程实训\\mall\\src\\main\\resources\\static\\banner-img";

    // 允许上传的文件类型
    private final List<String> ALLOW_TYPES = Arrays.asList("jpg", "jpeg", "png");
        public String uploadSingleFile(MultipartFile file) {
            // 1. 校验文件非空
            if (file.isEmpty()) {
            return null ;
            }
            // 2. 校验文件类型
            String filename = file.getOriginalFilename();
            String suffix = StringUtils.getFilenameExtension(filename);
            if (suffix == null || !ALLOW_TYPES.contains(suffix.toLowerCase())) {
            return null ;
            }
            // 3. 创建上传目录（如果不存在）
            File uploadFolder = new File(FILE_UPLOAD_PATH);
            if (!uploadFolder.exists()) {
            uploadFolder.mkdirs();
            }
            // 4. 生成带有时间戳的唯一文件名
            DateTimeFormatter formatter =
            DateTimeFormatter.ofPattern("yyyyMMdd_HHmmssSSS_");
            String newFilename = LocalDateTime.now().format(formatter) + filename;
            String newFilePath = FILE_UPLOAD_PATH + newFilename;
            // 5. 保存文件，并添加数据库记录
            return newFilePath;
    }
}