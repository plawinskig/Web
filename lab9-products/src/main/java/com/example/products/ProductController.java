package com.example.products;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class ProductController {
	private final ProductService productService;

	public ProductController(ProductService productService) {
		this.productService = productService;
	}

	@GetMapping("/")
	public String home() {
		return "redirect:/products";
	}

	@GetMapping("/products")
	public String list(Model model) {
		model.addAttribute("products", productService.findAll());
		return "product/index";
	}

	@GetMapping("/products/add")
	public String addForm(Model model) {
		model.addAttribute("product", new Product());
		return "product/add";
	}

	@PostMapping("/products/add")
	public String add(@ModelAttribute Product product, Model model) {
		if (!productService.add(product)) {
			model.addAttribute("error", "Produkt o Id " + product.getId() + " już istnieje.");
			return "product/add";
		}
		return "redirect:/products";
	}

	@GetMapping("/products/{id}")
	public String details(@PathVariable long id, Model model) {
		model.addAttribute("product", findProductOrThrow(id));
		return "product/details";
	}

	@GetMapping("/products/{id}/edit")
	public String editForm(@PathVariable long id, Model model) {
		model.addAttribute("product", findProductOrThrow(id));
		return "product/edit";
	}

	@PostMapping("/products/{id}/edit")
	public String edit(@PathVariable long id, @ModelAttribute Product product) {
		// The id comes from the URL, so editing can never change it into a duplicate.
		product.setId(id);
		productService.update(product);
		return "redirect:/products";
	}

	@PostMapping("/products/{id}/delete")
	public String delete(@PathVariable long id) {
		productService.delete(id);
		return "redirect:/products";
	}

	private Product findProductOrThrow(long id) {
		return productService.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product " + id + " not found"));
	}
}
