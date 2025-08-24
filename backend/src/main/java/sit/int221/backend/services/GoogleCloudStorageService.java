package sit.int221.backend.services;

import com.google.cloud.storage.*;
import com.google.api.gax.paging.Page;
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

    public void deleteFolder(String folderPath) {
        // Ensure folder path ends with "/" for proper prefix matching
        String prefix = folderPath.endsWith("/") ? folderPath : folderPath + "/";
        
        // List all blobs in the folder
        Page<Blob> blobs = storage.list(bucketName, Storage.BlobListOption.prefix(prefix));
        
        // Delete all blobs in the folder
        for (Blob blob : blobs.iterateAll()) {
            storage.delete(blob.getBlobId());
        }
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

    public String renameFile(String sourceKey, String targetKey) throws IOException {
        BlobId sourceId = BlobId.of(bucketName, sourceKey);
        Blob sourceBlob = storage.get(sourceId);
        if (sourceBlob == null) {
            throw new IOException("Source file not found: " + sourceKey);
        }

        BlobId targetId = BlobId.of(bucketName, targetKey);
        Blob existingTarget = storage.get(targetId);
        if (existingTarget != null) {
            storage.delete(targetId);
        }

        BlobInfo targetInfo = BlobInfo.newBuilder(targetId)
                .setContentType(sourceBlob.getContentType())
                .build();
        Storage.CopyRequest copyRequest = Storage.CopyRequest.newBuilder()
                .setSource(sourceBlob.getBlobId())
                .setTarget(targetInfo)
                .build();
        storage.copy(copyRequest);

        storage.delete(sourceId);

        return generatePublicUrl(targetKey);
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
    
    public String uploadToGcs(MultipartFile file, Integer saleItemId, int targetOrder) throws IOException {
        String extension = getFileExtension(file.getOriginalFilename());
        String fileName = saleItemId + "-" + targetOrder + extension;
        String blobName = "saleitems/" + saleItemId + "/" + fileName;
        
        BlobId blobId = BlobId.of(bucketName, blobName);
        BlobInfo blobInfo = BlobInfo.newBuilder(blobId)
                .setContentType(file.getContentType())
                .build();
        
        storage.create(blobInfo, file.getBytes());
        
        return fileName;
    }
    
    private String getFileExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return "";
        }
        return fileName.substring(fileName.lastIndexOf("."));
    }
    
    public void deleteFromGcs(Integer saleItemId, String fileName) {
        String blobName = "saleitems/" + saleItemId + "/" + fileName;
        BlobId blobId = BlobId.of(bucketName, blobName);
        storage.delete(blobId);
    }
    
    public String generatePublicUrl(Integer saleItemId, String fileName) {
        String blobName = "saleitems/" + saleItemId + "/" + fileName;
        return generatePublicUrl(blobName);
    }
    
    public void renameFile(Integer saleItemId, String oldFileName, String newFileName) throws IOException {
        String oldBlobName = "saleitems/" + saleItemId + "/" + oldFileName;
        String newBlobName = "saleitems/" + saleItemId + "/" + newFileName;
        
        BlobId oldBlobId = BlobId.of(bucketName, oldBlobName);
        Blob oldBlob = storage.get(oldBlobId);
        if (oldBlob == null) {
            throw new IOException("Source file not found: " + oldBlobName);
        }

        BlobId newBlobId = BlobId.of(bucketName, newBlobName);
        
        // Check if target file exists and delete it
        Blob existingNewBlob = storage.get(newBlobId);
        if (existingNewBlob != null) {
            storage.delete(newBlobId);
        }
        
        // Copy the file to new location
        BlobInfo newBlobInfo = BlobInfo.newBuilder(newBlobId)
                .setContentType(oldBlob.getContentType())
                .build();
        Storage.CopyRequest copyRequest = Storage.CopyRequest.newBuilder()
                .setSource(oldBlob.getBlobId())
                .setTarget(newBlobInfo)
                .build();
        storage.copy(copyRequest);
        
        // Verify the copy was successful
        Blob newBlob = storage.get(newBlobId);
        if (newBlob == null) {
            throw new IOException("Failed to copy file to new location: " + newBlobName);
        }
        
        // Delete the old file
        storage.delete(oldBlobId);
    }
}

