package com.nguyenduchoc.bt9.legacy.utils;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Logger;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import com.nguyenduchoc.bt9.legacy.validation.FormValidation.FieldError;

@Component
public class CloudinaryAvatarStorage {
    private static final Logger LOG = Logger.getLogger(CloudinaryAvatarStorage.class.getName());
    private static final String AVATAR_PREFIX = "shop-24162039/profiles/";
    private static final String CATEGORY_PREFIX = "shop-24162039/categories/";
    private final Cloudinary client;

    public record Avatar(String url, String publicId) { }

    public CloudinaryAvatarStorage(@Value("${cloudinary.url:}") String url) {
        client = configuredClient(url);
    }

    public Avatar upload(MultipartFile file) throws IOException {
        return upload(file, AVATAR_PREFIX, "avatar", "ảnh đại diện");
    }

    public Avatar uploadCategory(MultipartFile file) throws IOException {
        return upload(file, CATEGORY_PREFIX, "icon", "ảnh danh mục");
    }

    private Avatar upload(MultipartFile file, String prefix, String field, String label) throws IOException {
        if (file == null || file.isEmpty()) return null;
        ImageStorage.readUpload(file, field);
        if (client == null) throw new FieldError(field, "Chưa cấu hình Cloudinary để tải " + label + ".");
        String publicId = prefix + UUID.randomUUID();
        try (InputStream input = file.getInputStream()) {
            Map<?, ?> result = client.uploader().upload(input.readAllBytes(), ObjectUtils.asMap(
                    "resource_type", "image", "public_id", publicId, "overwrite", false));
            Object secureUrl = result.get("secure_url");
            if (secureUrl instanceof String url && publicId.equals(result.get("public_id"))
                    && url.length() <= 255 && isHttpsUrl(url)) return new Avatar(url, publicId);
        } catch (IOException | RuntimeException e) {
            discard(publicId, prefix);
            throw new FieldError(field, "Không tải được ảnh lên Cloudinary. Vui lòng thử lại.");
        }
        discard(publicId, prefix);
        throw new FieldError(field, "Cloudinary không trả về đường dẫn ảnh hợp lệ.");
    }

    public void discard(String publicId) {
        discard(publicId, AVATAR_PREFIX);
    }

    public void discardCategory(String publicId) {
        discard(publicId, CATEGORY_PREFIX);
    }

    public void discardCategoryUrl(String url) {
        if (url == null) return;
        try {
            URI uri = URI.create(url);
            if (!"https".equalsIgnoreCase(uri.getScheme()) || !uri.getHost().endsWith(".cloudinary.com")) return;
            String path = uri.getPath();
            int start = path.indexOf("/" + CATEGORY_PREFIX);
            if (start < 0 || !path.endsWith(".png") && !path.endsWith(".jpg") && !path.endsWith(".jpeg")) return;
            String publicId = path.substring(start + 1, path.lastIndexOf('.'));
            if (publicId.matches("shop-24162039/categories/[a-f0-9-]{36}")) discardCategory(publicId);
        } catch (IllegalArgumentException ignored) {
            // External image URLs are not owned by this application.
        }
    }

    private void discard(String publicId, String prefix) {
        if (client == null || publicId == null || !publicId.startsWith(prefix)) return;
        try {
            client.uploader().destroy(publicId, ObjectUtils.asMap("resource_type", "image", "invalidate", true));
        } catch (IOException | RuntimeException e) {
            LOG.warning("Could not remove the obsolete Cloudinary profile image.");
        }
    }

    private static boolean isHttpsUrl(String value) {
        URI url = URI.create(value);
        return "https".equalsIgnoreCase(url.getScheme()) && url.getHost() != null && url.getUserInfo() == null;
    }

    private static Cloudinary configuredClient(String url) {
        try {
            if (url == null || url.isBlank()) return null;
            Cloudinary cloudinary = new Cloudinary(url.trim());
            cloudinary.config.timeout = 10;
            return cloudinary;
        } catch (RuntimeException e) {
            LOG.warning("Could not read Cloudinary configuration.");
            return null;
        }
    }
}
