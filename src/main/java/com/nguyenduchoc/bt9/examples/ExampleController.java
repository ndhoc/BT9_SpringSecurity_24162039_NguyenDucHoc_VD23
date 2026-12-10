package com.nguyenduchoc.bt9.examples;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestParam;
import com.nguyenduchoc.bt9.ShopCatalog;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ExampleController {
    private final ShopCatalog catalog;

    public ExampleController(ShopCatalog catalog) {
        this.catalog = catalog;
    }

    @GetMapping({"/", "/home"})
    String home(Model model) {
        model.addAttribute("featuredProducts", catalog.featured());
        return "bt9/examples/home";
    }

    @GetMapping("/catalog")
    String catalog(@RequestParam(defaultValue = "") String q,
            @RequestParam(defaultValue = "") String category, Model model) {
        model.addAttribute("items", catalog.search(q, category));
        model.addAttribute("categories", catalog.categories());
        model.addAttribute("selectedCategory", category);
        model.addAttribute("q", q);
        return "bt9/examples/catalog";
    }

    @GetMapping({"/catalog/detail", "/products/detail"})
    String product(@RequestParam int id, Model model) {
        model.addAttribute("product", catalog.find(id));
        return "bt9/examples/catalog-detail";
    }

    @GetMapping("/login")
    String login() {
        return "bt9/examples/login";
    }

    @GetMapping("/profile")
    String profile() {
        return "bt9/examples/profile";
    }
}
