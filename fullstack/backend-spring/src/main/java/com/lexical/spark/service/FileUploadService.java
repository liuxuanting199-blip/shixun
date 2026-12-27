package com.lexical.spark.service;

import com.lexical.spark.exception.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import javax.imageio.ImageIO;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

/**
 * 文件上传服务: 封面图片 / 音频文件
 */
@Service
public class FileUploadService {

    @Value("${lexical.upload.dir:./uploads}")
    private String uploadDir;

    @Value("${lexical.upload.max-size:10485760}")
    private long maxSize;

    private static final List<String> ALLOWED_AUDIO = List.of("mp3", "wav", "m4a", "ogg", "aac", "flac");
    private static final List<String> ALLOWED_IMAGE = List.of("jpg", "jpeg", "png", "webp", "gif");
    private static final List<String> ALLOWED_AVATAR = List.of("jpg", "jpeg", "png", "webp");
    private static final long MAX_AVATAR_SIZE = 5L * 1024 * 1024;

    /**
     * 上传封面图片
     */
    public String uploadCover(MultipartFile file) {
        validateFile(file, ALLOWED_IMAGE, "image");
        return saveFile(file, "covers");
    }

    /** Upload a learner avatar with a deliberately narrower format and size policy. */
    public String uploadAvatar(MultipartFile file) {
        if (file != null && file.getSize() > MAX_AVATAR_SIZE) {
            throw BusinessException.badRequest("头像图片不能超过 5MB");
        }
        validateFile(file, ALLOWED_AVATAR, "image");
        return saveFile(file, "avatars");
    }

    /**
     * 上传音频文件
     */
    public String uploadAudio(MultipartFile file) {
        validateFile(file, ALLOWED_AUDIO, "audio");
        return saveFile(file, "audio");
    }

    private void validateFile(MultipartFile file, List<String> allowedExtensions, String kind) {
        if (file == null || file.isEmpty()) {
            throw BusinessException.badRequest("文件不能为空");
        }
        if (file.getSize() > maxSize) {
            throw BusinessException.badRequest("文件大小超过限制 (最大 " + (maxSize / 1024 / 1024) + "MB)");
        }
        String original = file.getOriginalFilename();
        if (original == null) throw BusinessException.badRequest("文件名无效");
        String ext = "";
        int dot = original.lastIndexOf('.');
        if (dot > 0) ext = original.substring(dot + 1).toLowerCase();
        if (!allowedExtensions.contains(ext)) {
            throw BusinessException.badRequest("不支持的文件格式, 仅支持: " + String.join(", ", allowedExtensions));
        }
        validateSignature(file, kind);
    }

    private void validateSignature(MultipartFile file, String kind) {
        try {
            if ("image".equals(kind)) {
                byte[] header;
                try (InputStream input = file.getInputStream()) {
                    header = input.readNBytes(12);
                }
                boolean webp = header.length >= 12 && startsWith(header, "RIFF")
                        && header[8] == 'W' && header[9] == 'E' && header[10] == 'B' && header[11] == 'P';
                if (!webp) {
                    try (InputStream input = file.getInputStream()) {
                        if (ImageIO.read(input) == null) {
                            throw BusinessException.badRequest("图片内容无效或与扩展名不符");
                        }
                    }
                }
                return;
            }
            byte[] header = new byte[12];
            int read;
            try (InputStream input = file.getInputStream()) {
                read = input.read(header);
            }
            boolean valid = read >= 4 && (
                    startsWith(header, "ID3") ||
                    ((header[0] & 0xFF) == 0xFF && (header[1] & 0xE0) == 0xE0) ||
                    startsWith(header, "RIFF") || startsWith(header, "OggS") || startsWith(header, "fLaC") ||
                    (read >= 8 && header[4] == 'f' && header[5] == 't' && header[6] == 'y' && header[7] == 'p')
            );
            if (!valid) throw BusinessException.badRequest("音频内容无效或与扩展名不符");
        } catch (BusinessException exception) {
            throw exception;
        } catch (IOException exception) {
            throw BusinessException.badRequest("无法校验上传文件");
        }
    }

    private boolean startsWith(byte[] bytes, String signature) {
        byte[] expected = signature.getBytes(java.nio.charset.StandardCharsets.US_ASCII);
        if (bytes.length < expected.length) return false;
        for (int i = 0; i < expected.length; i++) {
            if (bytes[i] != expected[i]) return false;
        }
        return true;
    }

    private String saveFile(MultipartFile file, String subDir) {
        try {
            String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
            Path targetDir = Paths.get(uploadDir, subDir, date);
            Files.createDirectories(targetDir);

            String original = file.getOriginalFilename();
            String ext = "";
            if (original != null) {
                int dot = original.lastIndexOf('.');
                if (dot > 0) ext = original.substring(dot);
            }
            String filename = UUID.randomUUID().toString().replace("-", "") + ext;
            Path target = targetDir.resolve(filename);
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

            // 返回可访问的 URL
            return "/uploads/" + subDir + "/" + date + "/" + filename;
        } catch (IOException e) {
            throw new RuntimeException("文件保存失败: " + e.getMessage(), e);
        }
    }
}
