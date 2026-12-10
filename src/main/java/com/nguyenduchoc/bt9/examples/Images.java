package com.nguyenduchoc.bt9.examples;


import java.io.IOException;
import java.net.URI;
import java.util.Map;
import java.util.UUID;
import javax.imageio.ImageIO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;
import com.cloudinary.Cloudinary;

@Service
class Images {
    private static final String PREFIX = "bt9-examples/";
    private static final java.util.logging.Logger LOG = java.util.logging.Logger.getLogger(Images.class.getName());
    private final Cloudinary cloud;

    Images(@Value("${app.cloudinary.url}") String url) {
        cloud = url.isBlank() ? null : new Cloudinary(url);
        if (cloud != null) {
            cloud.config.timeout = 10;
        }
    }

    record Image(String url, String id) {
    }

    Image upload(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return null;
        }
        if (file.getSize() > 3L * 1024 * 1024) {
            throw new FormProblem("Ảnh tối đa 3 MB.");
        }
        if (cloud == null) {
            throw new FormProblem("Cần cấu hình CLOUDINARY_URL để tải ảnh.");
        }
        String id = PREFIX + UUID.randomUUID();
        try {
            byte[] bytes = file.getBytes();
            try (var input = ImageIO.createImageInputStream(new java.io.ByteArrayInputStream(bytes))) {
                if (input == null) {
                    throw new FormProblem("Chỉ chấp nhận ảnh JPG, PNG hoặc GIF.");
                }
                var readers = ImageIO.getImageReaders(input);
                if (!readers.hasNext()) {
                    throw new FormProblem("Chỉ chấp nhận ảnh JPG, PNG hoặc GIF.");
                }
                var reader = readers.next();
                try {
                    reader.setInput(input);
                    if (!java.util.Set.of("JPEG", "png", "gif").contains(reader.getFormatName())
                            || reader.getWidth(0) > 5000 || reader.getHeight(0) > 5000) {
                        throw new FormProblem("Ảnh phải là JPG, PNG hoặc GIF và tối đa 5000 px mỗi chiều.");
                    }
                    reader.read(0);
                } finally {
                    reader.dispose();
                }
            }
            Map<?, ?> result = uploadToCloudinary(bytes, id);
            String url = String.valueOf(result.get("secure_url"));
            if (!id.equals(result.get("public_id")) || url.length() > 512 || !"https".equals(URI.create(url).getScheme())) {
                throw new IOException("Unexpected image response");
            }
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override public void afterCompletion(int status) {
                    if (status != STATUS_COMMITTED) {
                        discard(id);
                    }
                }
            });
            return new Image(url, id);
        } catch (IOException | IllegalArgumentException ex) {
            discard(id);
            throw new FormProblem("Không thể tải ảnh lên Cloudinary.");
        }
    }

    private Map<?, ?> uploadToCloudinary(byte[] bytes, String id) throws IOException {
        try {
            return cloud.uploader().upload(bytes, Map.of("resource_type", "image", "public_id", id, "overwrite", false));
        } catch (RuntimeException ex) {
            // The SDK also reports failures returned by the API as RuntimeException.
            throw new IOException("Cloudinary rejected the upload", ex);
        }
    }

    void deleteAfterCommit(String id) {
        if (id == null) {
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override public void afterCommit() {
                discard(id);
            }
        });
    }

    private void discard(String id) {
        if (cloud != null && id.startsWith(PREFIX)) {
            try {
                cloud.uploader().destroy(id, Map.of("resource_type", "image", "invalidate", true));
            } catch (IOException | RuntimeException ex) {
                LOG.warning("Không thể xóa ảnh Cloudinary: " + id);
            }
        }
    }
}
