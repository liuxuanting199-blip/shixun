package com.lexical.spark.controller;

import com.lexical.spark.service.ContentImportService;
import com.lexical.spark.util.ApiResponse;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/admin/content")
public class AdminContentImportController {
    private final ContentImportService contentImportService;

    public AdminContentImportController(ContentImportService contentImportService) {
        this.contentImportService = contentImportService;
    }

    @PostMapping(value = "/import-txt", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<ContentImportService.ImportResult> importTxt(
            @RequestParam Long storyId,
            @RequestParam String chapterTitle,
            @RequestParam(required = false) String chapterTitleCn,
            @RequestParam(required = false) String sourceTitle,
            @RequestParam(required = false) String author,
            @RequestParam String licenseCode,
            @RequestParam(required = false) String evidenceUrl,
            @RequestParam(defaultValue = "false") boolean commercialUse,
            @RequestParam(defaultValue = "false") boolean derivativeUse,
            @RequestParam(defaultValue = "true") boolean aiProcessingAllowed,
            @RequestParam boolean rightsConfirmed,
            @RequestParam("file") MultipartFile file) {
        return ApiResponse.success(contentImportService.importTxt(
                storyId, chapterTitle, chapterTitleCn, sourceTitle, author, licenseCode, evidenceUrl,
                commercialUse, derivativeUse, aiProcessingAllowed, rightsConfirmed, file));
    }
}
