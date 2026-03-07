package LeThanhDo_2280600690.demo.controller;

import LeThanhDo_2280600690.demo.repository.ProductRepository;
import LeThanhDo_2280600690.demo.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class HomeController {

    @Autowired
    private final CategoryService categoryService;

    @Autowired
    private final ProductRepository productRepository;

    @GetMapping("/")
    public String hello(Model model) {
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("products", productRepository.findAll());
        return "home";
    }
}

