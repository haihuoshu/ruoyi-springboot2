package com.ruoyi.web.controller.common;

import com.alibaba.fastjson2.JSON;
import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.utils.ServletUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.file.FileUploadUtils;
import com.ruoyi.common.utils.file.FileUtils;
import com.ruoyi.framework.config.ServerConfig;
import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

/**
 * 通用请求处理
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/common")
public class CommonController {

    private static final Logger log = LoggerFactory.getLogger(CommonController.class);

    @Resource
    private ServerConfig serverConfig;

    private static final String FILE_DELIMITER = ",";

    /**
     * 通用下载请求
     *
     * @param fileName 文件名称
     * @param delete   是否删除
     */
    @GetMapping("/download")
    public void fileDownload(String fileName, Boolean delete, HttpServletResponse response) {
        if (StringUtils.isBlank(fileName) || !FileUtils.checkAllowDownload(fileName)) {
            renderDownloadError(response, StringUtils.format("文件名称({})非法，不允许下载。 ", fileName), null);
            return;
        }
        String realFileName = System.currentTimeMillis() + fileName.substring(fileName.indexOf("_") + 1);
        String filePath = RuoYiConfig.getDownloadPath() + fileName;
        File file = new File(filePath);
        if (!file.isFile()) {
            renderDownloadError(response, "文件不存在或已被删除", null);
            return;
        }
        try {
            response.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE);
            FileUtils.setAttachmentResponseHeader(response, realFileName);
            writeFile(file, response);
            if (delete) {
                FileUtils.deleteFile(filePath);
            }
        } catch (Exception e) {
            renderDownloadError(response, "下载文件失败", e);
        }
    }

    /**
     * 通用上传请求（单个）
     */
    @PostMapping("/upload")
    public R<Void> uploadFile(MultipartFile file) {
        try {
            // 上传文件路径
            String filePath = RuoYiConfig.getUploadPath();
            // 上传并返回新文件名称
            String fileName = FileUploadUtils.upload(filePath, file);
            String url = serverConfig.getUrl() + fileName;
            R<Void> ajax = R.ok();
            ajax.put("url", url);
            ajax.put("fileName", fileName);
            ajax.put("newFileName", FileUtils.getName(fileName));
            ajax.put("originalFilename", file.getOriginalFilename());
            return ajax;
        } catch (Exception e) {
            return R.fail(e.getMessage());
        }
    }

    /**
     * 通用上传请求（多个）
     */
    @PostMapping("/uploads")
    public R<Void> uploadFiles(List<MultipartFile> files) {
        try {
            // 上传文件路径
            String filePath = RuoYiConfig.getUploadPath();
            List<String> urls = new ArrayList<>();
            List<String> fileNames = new ArrayList<>();
            List<String> newFileNames = new ArrayList<>();
            List<String> originalFilenames = new ArrayList<>();
            for (MultipartFile file : files) {
                // 上传并返回新文件名称
                String fileName = FileUploadUtils.upload(filePath, file);
                String url = serverConfig.getUrl() + fileName;
                urls.add(url);
                fileNames.add(fileName);
                newFileNames.add(FileUtils.getName(fileName));
                originalFilenames.add(file.getOriginalFilename());
            }
            R<Void> ajax = R.ok();
            ajax.put("urls", StringUtils.join(urls, FILE_DELIMITER));
            ajax.put("fileNames", StringUtils.join(fileNames, FILE_DELIMITER));
            ajax.put("newFileNames", StringUtils.join(newFileNames, FILE_DELIMITER));
            ajax.put("originalFilenames", StringUtils.join(originalFilenames, FILE_DELIMITER));
            return ajax;
        } catch (Exception e) {
            return R.fail(e.getMessage());
        }
    }

    /**
     * 本地资源通用下载
     */
    @GetMapping("/download/resource")
    public void resourceDownload(String resource, HttpServletResponse response) {
        if (StringUtils.isBlank(resource) || !FileUtils.checkAllowDownload(resource)) {
            renderDownloadError(response, StringUtils.format("资源文件({})非法，不允许下载。 ", resource), null);
            return;
        }
        // 本地资源路径
        String localPath = RuoYiConfig.getProfile();
        // 数据库资源地址
        String downloadPath = localPath + FileUtils.stripPrefix(resource);
        File file = new File(downloadPath);
        if (!file.isFile()) {
            renderDownloadError(response, "资源文件不存在或已被删除", null);
            return;
        }
        try {
            // 下载名称
            String downloadName = StringUtils.substringAfterLast(downloadPath, "/");
            response.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE);
            FileUtils.setAttachmentResponseHeader(response, downloadName);
            writeFile(file, response);
        } catch (Exception e) {
            renderDownloadError(response, "下载文件失败", e);
        }
    }

    /**
     * 写出文件内容（不关闭响应输出流，便于异常时仍可返回错误响应）
     *
     * @param file     待下载文件
     * @param response 响应对象
     * @throws Exception 读取或写出失败
     */
    private void writeFile(File file, HttpServletResponse response) throws Exception {
        try (InputStream in = Files.newInputStream(file.toPath())) {
            ServletOutputStream out = response.getOutputStream();
            IOUtils.copy(in, out);
            out.flush();
        }
    }

    /**
     * 输出下载错误响应（响应未提交时返回 JSON；已提交时仅记录日志）
     *
     * @param response 响应对象
     * @param message  错误提示
     * @param e        异常（无异常时为 null）
     */
    private void renderDownloadError(HttpServletResponse response, String message, Exception e) {
        if (e != null) {
            log.error("下载文件失败：{}", message, e);
        } else {
            log.warn("下载请求被拒绝：{}", message);
        }
        if (response.isCommitted()) {
            log.warn("响应已提交，无法返回下载错误信息：{}", message);
            return;
        }
        try {
            response.reset();
            ServletUtils.renderString(response, JSON.toJSONString(R.fail(message)));
        } catch (Exception ex) {
            log.error("输出下载错误响应失败", ex);
        }
    }
}
