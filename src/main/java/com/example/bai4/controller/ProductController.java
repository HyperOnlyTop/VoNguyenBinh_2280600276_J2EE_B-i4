package com.example.bai4.controller;

import com.example.bai4.model.Category;
import com.example.bai4.model.Product;
import com.example.bai4.service.CategoryService;
import com.example.bai4.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Controller
@RequestMapping("/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    @Autowired
    private CategoryService categoryService;

    // Test endpoint to verify controller is working
    @GetMapping
    public String Index(Model model) {
        System.out.println("=== ProductController.Index() called ===");
        System.out.println("Products count: " + productService.getAll().size());
        model.addAttribute("listproduct", productService.getAll());
        return "product/products";
    }

   
    @GetMapping("/create")
    public String Create(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("categories", categoryService.getAll());
        return "product/create";
    }

    
    @PostMapping("/create")
    public String Create(
            @Valid Product newProduct,
            BindingResult result,
            @RequestParam("category.id") int categoryId,
            @RequestParam(value = "imageProduct", required = false) MultipartFile imageProduct,
            Model model
    ) {
        if (result.hasErrors()) {
            model.addAttribute("product", newProduct);
            model.addAttribute("categories", categoryService.getAll());
            return "product/create";
        }

       
        if (imageProduct != null && !imageProduct.isEmpty()) {
            productService.updateImage(newProduct, imageProduct);
        }

      
        Category selectedCategory = categoryService.get(categoryId);
        newProduct.setCategory(selectedCategory);

        productService.add(newProduct);
        return "redirect:/products";
    }

    
    @GetMapping("/edit/{id}")
    public String Edit(@PathVariable int id, Model model) {
        Product find = productService.get(id);
        if (find == null) {
            return "error/404";
        }

        model.addAttribute("product", find);
        model.addAttribute("categories", categoryService.getAll());
        return "product/edit";
    }

    
    @PostMapping("/edit/{id}")
    public String Edit(
            @PathVariable int id,
            @Valid Product editProduct,
            BindingResult result,
            @RequestParam(value = "imageProduct", required = false) MultipartFile imageProduct,
            Model model
    ) {
        if (result.hasErrors()) {
            model.addAttribute("product", editProduct);
            model.addAttribute("categories", categoryService.getAll());
            return "product/edit";
        }

        editProduct.setId(id);

        if (imageProduct != null && !imageProduct.isEmpty()) {
            productService.updateImage(editProduct, imageProduct);
        }

        productService.update(editProduct);
        return "redirect:/products";
    }

    @PostMapping("/delete/{id}")
    public String Delete(@PathVariable int id) {
        Product product = productService.get(id);
        if (product != null) {
            productService.delete(id);
        }
        return "redirect:/products";
    }
}