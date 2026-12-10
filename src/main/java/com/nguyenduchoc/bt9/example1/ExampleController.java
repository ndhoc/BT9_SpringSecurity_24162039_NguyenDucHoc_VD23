package com.nguyenduchoc.bt9.example1;

import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestParam;
import com.nguyenduchoc.bt9.ShopCatalog;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

@Controller
public class ExampleController {
    private final UserRepository users;
    private final UserMapper mapper;
    private final ShopCatalog catalog;

    public ExampleController(UserRepository users, UserMapper mapper, ShopCatalog catalog) {
        this.users = users;
        this.mapper = mapper;
        this.catalog = catalog;
    }

    @ModelAttribute("account")
    UserSummary account(Principal principal) {
        if (principal == null) {
            return null;
        }
        return users.findByEmailIgnoreCase(principal.getName())
                .map(mapper::toSummary)
                .orElse(null);
    }

    @GetMapping({"/", "/home"})
    String home(Model model) {
        model.addAttribute("featuredProducts", catalog.featured());
        return "bt9/example1/home";
    }

    @GetMapping({"/catalog", "/products"})
    String catalog(@RequestParam(defaultValue = "") String q,
            @RequestParam(defaultValue = "") String category, Model model) {
        model.addAttribute("items", catalog.search(q, category));
        model.addAttribute("categories", catalog.categories());
        model.addAttribute("selectedCategory", category);
        model.addAttribute("q", q);
        return "bt9/example1/catalog";
    }

    @GetMapping({"/catalog/detail", "/products/detail"})
    String product(@RequestParam int id, Model model) {
        model.addAttribute("product", catalog.find(id));
        return "bt9/example1/catalog-detail";
    }

    @GetMapping("/login")
    String login() {
        return "bt9/example1/login";
    }

    @GetMapping("/dashboard")
    String dashboard() {
        return "bt9/example1/dashboard";
    }
}
