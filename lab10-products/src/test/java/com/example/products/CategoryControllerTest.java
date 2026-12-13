package com.example.products;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Runs against an in-memory database shared by all test classes, so the sample data
// is only read and every changing test works on categories and products it creates itself.
@SpringBootTest
@AutoConfigureMockMvc
@AutoConfigureTestDatabase
class CategoryControllerTest {
	private static final long MISSING_ID = 999_999;

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private CategoryRepository categoryRepository;

	@Autowired
	private ProductRepository productRepository;

	@Test
	void categoryTableShowsSampleCategoriesInsideLayoutWithMenu() throws Exception {
		mockMvc.perform(get("/categories"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("navbar")))
				.andExpect(content().string(containsString("Pieczywo")))
				.andExpect(content().string(containsString("K1")))
				.andExpect(content().string(containsString("Nabiał")))
				.andExpect(content().string(containsString("K2")))
				.andExpect(content().string(containsString("Mięso")))
				.andExpect(content().string(containsString("K3")));
	}

	@Test
	void addingCategoryStoresIt() throws Exception {
		mockMvc.perform(post("/categories/add")
						.param("name", "Słodycze")
						.param("code", "K10"))
				.andExpect(redirectedUrl("/categories"));

		assertTrue(categoryRepository.findAll().stream()
				.anyMatch(category -> category.getName().equals("Słodycze") && category.getCode().equals("K10")));
	}

	@Test
	void editChangesNameAndCode() throws Exception {
		Category category = categoryRepository.save(new Category("Ryby", "K11"));

		mockMvc.perform(get("/categories/{id}/edit", category.getId()))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Ryby")));

		mockMvc.perform(post("/categories/{id}/edit", category.getId())
						.param("name", "Owoce morza")
						.param("code", "K12"))
				.andExpect(redirectedUrl("/categories"));

		Category edited = categoryRepository.findById(category.getId()).orElseThrow();
		assertEquals("Owoce morza", edited.getName());
		assertEquals("K12", edited.getCode());
	}

	@Test
	void deletingCategoryAlsoDeletesItsProductsButNotOthers() throws Exception {
		Category removedCategory = categoryRepository.save(new Category("Warzywa", "K13"));
		Category keptCategory = categoryRepository.save(new Category("Owoce", "K14"));
		Product carrot = productRepository.save(new Product("Marchew", 1, 3, 5001, removedCategory));
		Product potato = productRepository.save(new Product("Ziemniaki", 2, 4, 5002, removedCategory));
		Product apple = productRepository.save(new Product("Jabłka", 1, 5, 5003, keptCategory));

		mockMvc.perform(post("/categories/{id}/delete", removedCategory.getId()))
				.andExpect(redirectedUrl("/categories"));

		assertTrue(categoryRepository.findById(removedCategory.getId()).isEmpty());
		assertTrue(productRepository.findById(carrot.getId()).isEmpty());
		assertTrue(productRepository.findById(potato.getId()).isEmpty());
		assertTrue(productRepository.findById(apple.getId()).isPresent());
	}

	@Test
	void missingCategoryReturnsNotFound() throws Exception {
		mockMvc.perform(get("/categories/{id}/edit", MISSING_ID))
				.andExpect(status().isNotFound());
		mockMvc.perform(post("/categories/{id}/edit", MISSING_ID)
						.param("name", "Brak")
						.param("code", "K0"))
				.andExpect(status().isNotFound());
	}
}
