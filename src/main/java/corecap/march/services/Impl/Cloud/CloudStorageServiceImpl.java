package corecap.march.services.Impl.Cloud;

import java.io.FileInputStream;
import java.io.IOException;
import java.net.URL;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.google.auth.Credentials;
import com.google.auth.oauth2.ServiceAccountCredentials;
import com.google.cloud.storage.BlobInfo;
import com.google.cloud.storage.Storage;
import com.google.cloud.storage.StorageException;
import com.google.cloud.storage.StorageOptions;

import corecap.march.services.Interfaces.Cloud.CloudStorageService;
import io.github.cdimascio.dotenv.Dotenv;

@Service
public class CloudStorageServiceImpl implements CloudStorageService {
    private final Storage storage;
    private final String BUCKET_NAME = "corecap-pdfs";
    private final Dotenv dotenv = Dotenv.load();
    private final String credentialsPath = dotenv.get("GOOGLE_APPLICATION_CREDENTIALS");

    public CloudStorageServiceImpl() {
        try {
            if (credentialsPath == null || credentialsPath.isEmpty()) {
                throw new RuntimeException("GOOGLE_APPLICATION_CREDENTIALS not set in .env");
            }
            Credentials credentials = ServiceAccountCredentials.fromStream(new FileInputStream(credentialsPath));
            this.storage = StorageOptions.newBuilder().setCredentials(credentials).build().getService();
        } catch (IOException e) {
            throw new RuntimeException("Failed to load Google Cloud credentials from " + credentialsPath, e);
        }
    }

    public String uploadFile(MultipartFile file) {
        String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
        BlobInfo blobInfo = BlobInfo.newBuilder(BUCKET_NAME, fileName)
                .setContentType("application/pdf")
                .build();

        try {
            storage.create(blobInfo, file.getBytes());
            return fileName;
        } catch (IOException | StorageException e) {
            throw new RuntimeException("Error uploading file", e);
        }
    }

    public String generateSignedUrl(String fileName) {
        try {
            BlobInfo blobInfo = BlobInfo.newBuilder(BUCKET_NAME, fileName).build();
            URL signedUrl = storage.signUrl(blobInfo, 15, TimeUnit.MINUTES, Storage.SignUrlOption.withV4Signature());
            return signedUrl.toString();
        } catch (StorageException e) {
            throw new RuntimeException("Error generating signed URL", e);
        }
    }
}
