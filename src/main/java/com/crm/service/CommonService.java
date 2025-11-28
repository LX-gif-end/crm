package com.crm.service;

import com.crm.vo.FileUrlVO;
import org.springframework.web.multipart.MultipartFile;


public interface CommonService {
    /**
     * 文件上传
     * @param multipartFile 文件
     * @return 文件url
     */

    FileUrlVO upload(MultipartFile multipartFile);
}
