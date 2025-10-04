package com.sky.controller.admin;

import com.sky.result.Result;
import com.sky.utils.AliOSSUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/admin/common")
public class UploadController {
    @Autowired

    private AliOSSUtils ossUtils;
    //上传文件（图片）
    @PostMapping("/upload")
    public Result<String> upload(MultipartFile file) throws IOException {
        String url = ossUtils.upload(file);
        return Result.success(url);
    }
}
