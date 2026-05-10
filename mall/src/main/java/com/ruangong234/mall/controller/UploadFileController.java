package com.ruangong234.mall.controller;

import com.ruangong234.mall.common.ResponseResult;
import com.ruangong234.mall.service.impl.UploadServiceImpl;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

@Controller
@RequestMapping("/common")
@Slf4j
public class UploadFileController {
    @Autowired
    private UploadServiceImpl uploadService;
    @PostMapping("/admin/upload")
    @ResponseBody
    public ResponseResult upload(MultipartFile  file, HttpSession session) {
        ResponseResult responseResult = uploadService.uploadSingleFile(file, session);
        log.info("上传结果：{}", responseResult);
        return responseResult;
    }
}
