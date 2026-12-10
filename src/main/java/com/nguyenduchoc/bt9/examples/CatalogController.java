package com.nguyenduchoc.bt9.examples;


import java.security.Principal;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
class CatalogController {
    private final UserRepository users;
    private final ProductRepository products;
    private final CatalogService catalog;
    private final ProductMapper productMapper;
    private final UserMapper userMapper;

    CatalogController(UserRepository users, ProductRepository products, CatalogService catalog,
            ProductMapper productMapper, UserMapper userMapper) {
        this.users = users;
        this.products = products;
        this.catalog = catalog;
        this.productMapper = productMapper;
        this.userMapper = userMapper;
    }

    @GetMapping("/products")
    String products(Principal principal, @RequestParam(defaultValue = "") String q,
            @RequestParam(defaultValue = "0") int page, Model model) {
        long owner = catalog.owner(principal.getName()).getId();
        model.addAttribute("entries", products.findByOwnerIdAndNameContainingIgnoreCase(owner, q.strip(), paging(page)));
        model.addAttribute("count", products.countByOwnerId(owner));
        model.addAttribute("q", q);
        return "bt9/examples/products";
    }

    @GetMapping("/products/edit")
    String product(@RequestParam(required = false) Long id, Principal principal, Model model) {
        model.addAttribute("id", id);
        model.addAttribute("productForm", id == null ? new ProductForm("", "", null)
                : productMapper.toForm(catalog.product(id, catalog.owner(principal.getName()).getId())));
        return "bt9/examples/product-form";
    }

    @PostMapping("/products/edit")
    String saveProduct(@RequestParam(required = false) Long id, @Valid @ModelAttribute ProductForm form,
            BindingResult errors, @RequestParam(required = false) MultipartFile image, Principal principal, Model model) {
        model.addAttribute("id", id);
        if (!errors.hasErrors()) {
            try {
                catalog.saveProduct(id, catalog.owner(principal.getName()).getId(), form, image);
                return "redirect:/products";
            } catch (FormProblem ex) {
                model.addAttribute("problem", ex.getMessage());
            }
        }
        return "bt9/examples/product-form";
    }

    @PostMapping("/products/delete")
    String deleteProduct(@RequestParam long id, Principal principal) {
        catalog.deleteProduct(id, catalog.owner(principal.getName()).getId());
        return "redirect:/products";
    }

    @PostMapping("/avatar")
    String avatar(@RequestParam MultipartFile image, Principal principal, RedirectAttributes redirect) {
        try {
            catalog.changeAvatar(principal.getName(), image);
        } catch (FormProblem ex) {
            redirect.addFlashAttribute("problem", ex.getMessage());
        }
        return "redirect:/profile";
    }

    @GetMapping("/admin/users")
    String users(@RequestParam(defaultValue = "") String q, @RequestParam(defaultValue = "0") int page, Model model) {
        String query = q.strip();
        var entries = users.findByUsernameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrFullNameContainingIgnoreCase(
                query, query, query, paging(page)).map(userMapper::toSummary);
        var productCounts = new java.util.HashMap<Long, Long>();
        if (!entries.isEmpty()) {
            var ids = entries.getContent().stream().map(UserSummary::id).toList();
            products.countForOwners(ids).forEach(row -> productCounts.put(row.getOwnerId(), row.getTotal()));
        }
        model.addAttribute("entries", entries);
        model.addAttribute("productCounts", productCounts);
        model.addAttribute("count", users.count());
        model.addAttribute("q", q);
        return "bt9/examples/users";
    }

    @GetMapping("/admin/users/edit")
    String user(@RequestParam(required = false) Long id, Model model) {
        model.addAttribute("id", id);
        if (id == null) {
            model.addAttribute("userForm", new UserForm("", "", "", "", "USER", true));
        } else {
            UserSummary user = userMapper.toSummary(catalog.user(id));
            model.addAttribute("userForm", new UserForm(user.username(), user.email(), user.fullName(),
                    "", user.roleName(), user.enabled()));
            model.addAttribute("productCount", products.countByOwnerId(id));
        }
        return "bt9/examples/user-form";
    }

    @PostMapping("/admin/users/edit")
    String saveUser(@RequestParam(required = false) Long id, @Valid @ModelAttribute UserForm form,
            BindingResult errors, Principal principal, Model model) {
        model.addAttribute("id", id);
        if (!errors.hasErrors()) {
            try {
                catalog.saveUser(id, form, principal.getName());
                return "redirect:/admin/users";
            } catch (FormProblem ex) {
                model.addAttribute("problem", ex.getMessage());
            } catch (DataIntegrityViolationException ex) {
                model.addAttribute("problem", "Email hoặc tên đăng nhập đã được sử dụng.");
            }
        }
        return "bt9/examples/user-form";
    }

    @PostMapping("/admin/users/delete")
    String deleteUser(@RequestParam long id, Principal principal, RedirectAttributes redirect) {
        try {
            catalog.deleteUser(id, principal.getName());
        } catch (FormProblem ex) {
            redirect.addFlashAttribute("problem", ex.getMessage());
        }
        return "redirect:/admin/users";
    }

    private static PageRequest paging(int page) {
        return PageRequest.of(Math.clamp(page, 0, 10_000), 10, Sort.by("id"));
    }
}
