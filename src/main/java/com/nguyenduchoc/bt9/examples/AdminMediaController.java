package com.nguyenduchoc.bt9.examples;


import java.io.IOException;
import java.nio.file.Files;
import java.security.Principal;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.nguyenduchoc.bt9.legacy.utils.VideoStorage;

@Controller
class AdminMediaController {
    private final UserRepository users;
    private final ProductRepository products;
    private final ManagedVideoRepository videos;
    private final CatalogService catalog;
    private final ProductMapper mapper;
    private final ManagedVideoService media;

    AdminMediaController(UserRepository users, ProductRepository products, ManagedVideoRepository videos,
            CatalogService catalog, ProductMapper mapper, ManagedVideoService media) {
        this.users = users;
        this.products = products;
        this.videos = videos;
        this.catalog = catalog;
        this.mapper = mapper;
        this.media = media;
    }

    @GetMapping("/dashboard")
    String dashboard(Model model) {
        model.addAttribute("userCount", users.count());
        model.addAttribute("productCount", products.count());
        model.addAttribute("videoCount", videos.count());
        model.addAttribute("recentProducts", products.findByNameContainingIgnoreCase("", paging(0, 4)).getContent());
        model.addAttribute("recentVideos", videos.findByTitleContainingIgnoreCase("", paging(0, 4)).getContent());
        return "bt9/examples/dashboard";
    }

    @GetMapping("/admin/products")
    String products(@RequestParam(defaultValue = "") String q, @RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("entries", products.findByNameContainingIgnoreCase(q.strip(), paging(page, 10)));
        model.addAttribute("q", q);
        return "bt9/examples/admin-products";
    }

    @GetMapping("/admin/products/edit")
    String product(@RequestParam(required = false) Long id, Model model) {
        model.addAttribute("id", id);
        model.addAttribute("adminMode", true);
        model.addAttribute("productForm", id == null ? new ProductForm("", "", null) : mapper.toForm(catalog.adminProduct(id)));
        return "bt9/examples/product-form";
    }

    @PostMapping("/admin/products/edit")
    String saveProduct(@RequestParam(required = false) Long id, @Valid @ModelAttribute ProductForm form,
            BindingResult errors, @RequestParam(required = false) MultipartFile image,
            Principal principal, Model model, RedirectAttributes flash) {
        model.addAttribute("id", id);
        model.addAttribute("adminMode", true);
        if (!errors.hasErrors()) {
            try {
                catalog.saveAdminProduct(id, catalog.owner(principal.getName()).getId(), form, image);
                flash.addFlashAttribute("success", "Đã lưu sản phẩm.");
                return "redirect:/admin/products";
            } catch (FormProblem ex) {
                model.addAttribute("problem", ex.getMessage());
            }
        }
        return "bt9/examples/product-form";
    }

    @PostMapping("/admin/products/delete")
    String deleteProduct(@RequestParam long id, RedirectAttributes flash) {
        catalog.deleteAdminProduct(id);
        flash.addFlashAttribute("success", "Đã xóa sản phẩm.");
        return "redirect:/admin/products";
    }

    @GetMapping("/admin/videos")
    String videos(@RequestParam(defaultValue = "") String q, @RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("entries", videos.findByTitleContainingIgnoreCase(q.strip(), paging(page, 10)));
        model.addAttribute("q", q);
        return "bt9/examples/admin-videos";
    }

    record VideoForm(@NotBlank @Size(max = 150) String title, @Size(max = 500) String description) {
    }

    @GetMapping("/admin/videos/edit")
    String video(@RequestParam(required = false) Long id, Model model) {
        ManagedVideo item = id == null ? null : media.get(id);
        model.addAttribute("id", id);
        model.addAttribute("videoForm", item == null ? new VideoForm("", "") : new VideoForm(item.getTitle(), item.getDescription()));
        return "bt9/examples/video-form";
    }

    @PostMapping("/admin/videos/edit")
    String saveVideo(@RequestParam(required = false) Long id, @Valid @ModelAttribute VideoForm form,
            BindingResult errors, @RequestParam(required = false) MultipartFile videoFile,
            Model model, RedirectAttributes flash) {
        model.addAttribute("id", id);
        if (!errors.hasErrors()) {
            try {
                media.save(id, form.title(), form.description(), videoFile);
                flash.addFlashAttribute("success", "Đã lưu video.");
                return "redirect:/admin/videos";
            } catch (FormProblem ex) {
                model.addAttribute("problem", ex.getMessage());
            }
        }
        return "bt9/examples/video-form";
    }

    @GetMapping("/admin/videos/file")
    ResponseEntity<Resource> videoFile(@RequestParam long id, HttpServletRequest request) throws IOException {
        ManagedVideo video = media.get(id);
        String filename = video.getFilename();
        if (!VideoStorage.isValidName(filename)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        Resource resource;
        if (video.isBundled()) {
            var url = request.getServletContext().getResource("/videos/" + filename);
            if (url == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND);
            }
            resource = new UrlResource(url);
        } else {
            var file = VideoStorage.directory().resolve(filename);
            if (!Files.isRegularFile(file)) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND);
            }
            resource = new FileSystemResource(file);
        }
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(VideoStorage.contentType(filename))).body(resource);
    }

    @PostMapping("/admin/videos/delete")
    String deleteVideo(@RequestParam long id, RedirectAttributes flash) {
        media.delete(id);
        flash.addFlashAttribute("success", "Đã xóa video.");
        return "redirect:/admin/videos";
    }

    private static PageRequest paging(int page, int size) {
        return PageRequest.of(Math.clamp(page, 0, 10_000), size, Sort.by(Sort.Direction.DESC, "id"));
    }
}
