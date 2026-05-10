package com.ruangong234.mall.service.impl;

import com.ruangong234.mall.common.ResponseResult;
import com.ruangong234.mall.dao.UploadMapper;
import com.ruangong234.mall.entity.FileUploadRecord;
import com.ruangong234.mall.service.UploadService;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

@Slf4j
@Service
public class UploadServiceImpl implements UploadService {
//    // 上传文件的保存路径
//    private final String FILE_UPLOAD_PATH = "../uploads/banner-img/";
@Value("${file.upload.path_1}")
    private String FILE_UPLOAD_PATH;
    // 允许上传的文件类型
    private final List<String> ALLOW_TYPES = Arrays.asList("jpg", "jpeg", "png");
    @Autowired
    private UploadMapper uploadMapper;

    @Override
    public ResponseResult uploadSingleFile(MultipartFile file, HttpSession session) {
        // 1. 校验文件非空
        if (file.isEmpty()) {
            return ResponseResult.fail("请选择要上传的文件");
        }
        // 2. 校验文件类型
        String filename = file.getOriginalFilename();
        String suffix = StringUtils.getFilenameExtension(filename);
        if (suffix == null || !ALLOW_TYPES.contains(suffix.toLowerCase())) {
            return ResponseResult.fail("不支持该文件类型！允许：" + String.join(",",
                    ALLOW_TYPES));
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
        String url = "/banner-img/" + newFilename;
        // 5. 保存文件，并添加数据库记录
        try {
            file.transferTo(new File(newFilePath));
            FileUploadRecord fileUploadRecord = new FileUploadRecord();
            fileUploadRecord.setFileName(filename);
            fileUploadRecord.setUploadTime(LocalDateTime.now());
            fileUploadRecord.setUploadUser(session.getAttribute("loginUserName").toString());
            uploadMapper.insert(fileUploadRecord);
            log.info("文件上传成功：{}", url);
        } catch (Exception e) {
            log.error("文件上传失败：{}", e.getMessage(), e); // 使用日志记录异常
            return ResponseResult.fail("文件上传失败");
        }
        return ResponseResult.success(url);
    }
}