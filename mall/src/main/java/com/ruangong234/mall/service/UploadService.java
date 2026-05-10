package com.ruangong234.mall.service;

import com.ruangong234.mall.common.ResponseResult;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.multipart.MultipartFile;

public interface UploadService {
    ResponseResult uploadSingleFile(MultipartFile file, HttpSession session);
}
