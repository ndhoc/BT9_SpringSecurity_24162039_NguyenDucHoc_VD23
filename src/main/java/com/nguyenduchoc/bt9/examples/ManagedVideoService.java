package com.nguyenduchoc.bt9.examples;


import java.io.IOException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import com.nguyenduchoc.bt9.legacy.utils.VideoStorage;
import com.nguyenduchoc.bt9.legacy.validation.FormValidation.FieldError;

@Service
class ManagedVideoService {
    private static final java.util.logging.Logger LOG = java.util.logging.Logger.getLogger(ManagedVideoService.class.getName());
    private final ManagedVideoRepository videos;

    ManagedVideoService(ManagedVideoRepository videos) {
        this.videos = videos;
    }

    ManagedVideo get(long id) {
        return videos.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @Transactional
    void save(Long id, String title, String description, MultipartFile upload) {
        ManagedVideo video = id == null ? new ManagedVideo() : get(id);
        if (id == null && (upload == null || upload.isEmpty())) {
            throw new FormProblem("Chọn video MP4, WebM hoặc OGG.");
        }
        video.update(title, description);
        if (upload != null && !upload.isEmpty()) {
            String previous = video.isBundled() ? null : video.getFilename();
            String replacement;
            try {
                replacement = VideoStorage.save(upload);
            } catch (FieldError ex) {
                throw new FormProblem(ex.getMessage());
            } catch (IOException ex) {
                throw new FormProblem("Không thể lưu tệp video.");
            }
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override public void afterCompletion(int status) {
                    discard(status == STATUS_COMMITTED ? previous : replacement);
                }
            });
            video.useFile(replacement, false);
        }
        videos.saveAndFlush(video);
    }

    @Transactional
    void delete(long id) {
        ManagedVideo video = get(id);
        videos.delete(video);
        if (!video.isBundled()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override public void afterCommit() {
                    discard(video.getFilename());
                }
            });
        }
    }

    private static void discard(String filename) {
        try {
            VideoStorage.delete(filename);
        } catch (IOException ex) {
            LOG.warning("Could not clean up an uploaded video.");
        }
    }
}
