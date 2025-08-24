package corecap.march.controllers.Courses;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import corecap.march.services.Interfaces.Cloud.CloudStorageService;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/api/storage")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class StorageController {
    private final CloudStorageService cloudStorageService;

    @PostMapping("/upload")
    public ResponseEntity<String> uploadFile(@RequestParam("file") MultipartFile file) {
        try {
            String fileUrl = cloudStorageService.uploadFile(file);
            return ResponseEntity.ok("File uploaded, url:" + fileUrl);
        } catch (RuntimeException e) {
            return ResponseEntity.status(500).body("File upload Failed" + e);
        }
    }
}
