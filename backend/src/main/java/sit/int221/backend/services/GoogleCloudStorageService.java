package sit.int221.backend.services;

import com.google.cloud.storage.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class GoogleCloudStorageService {

    private final Storage storage;

    @Value("${gcp.storage.bucket.name}")
    private String bucketName;

    public GoogleCloudStorageService(Storage storage) {
        this.storage = storage;
    }

    public String uploadFile(MultipartFile file, String folder) throws IOException {
        String fileName = generateFileName(file.getOriginalFilename());
        String blobName = folder + "/" + fileName;

        BlobId blobId = BlobId.of(bucketName, blobName);
        BlobInfo blobInfo = BlobInfo.newBuilder(blobId)
                .setContentType(file.getContentType())
                .build();

        storage.create(blobInfo, file.getBytes());

        return generatePublicUrl(blobName);
    }

    public String uploadFileWithCustomName(MultipartFile file, String folder, String customFileName) throws IOException {
        String blobName = folder + "/" + customFileName;

        BlobId blobId = BlobId.of(bucketName, blobName);
        BlobInfo blobInfo = BlobInfo.newBuilder(blobId)
                .setContentType(file.getContentType())
                .build();

        storage.create(blobInfo, file.getBytes());

        return generatePublicUrl(blobName);
    }

    public void deleteFile(String imageKey) {
        BlobId blobId = BlobId.of(bucketName, imageKey);
        storage.delete(blobId);
    }

    public byte[] downloadFile(String imageKey) throws IOException {
        BlobId blobId = BlobId.of(bucketName, imageKey);
        Blob blob = storage.get(blobId);
        if (blob == null) {
            throw new IOException("File not found: " + imageKey);
        }
        return blob.getContent();
    }

    public String generatePresignedUrl(String imageKey) {
        BlobId blobId = BlobId.of(bucketName, imageKey);
        BlobInfo blobInfo = BlobInfo.newBuilder(blobId).build();

        return storage.signUrl(blobInfo, 60, TimeUnit.MINUTES).toString();
    }

    private String generateFileName(String originalFileName) {
        String extension = "";
        if (originalFileName != null && originalFileName.contains(".")) {
            extension = originalFileName.substring(originalFileName.lastIndexOf("."));
        }
        return UUID.randomUUID().toString() + extension;
    }

    private String generatePublicUrl(String blobName) {
        return "https://storage.googleapis.com/" + bucketName + "/" + blobName;
    }
}

