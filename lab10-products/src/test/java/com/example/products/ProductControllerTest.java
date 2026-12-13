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
// is only read and every changing test works on products and categories it creates itself.
@SpringBootTest
@AutoConfigureMockMvc
@AutoConfigureTestDatabase
class ProductControllerTest {
	private static final long MISSING_ID = 999_999;

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ProductRepository productRepository;

	@Autowired
	private CategoryRepository categoryRepository;

	@Test
	void rootRedirectsToProductTable() throws Exception {
		mockMvc.perform(get("/"))
				.andExpect(redirectedUrl("/products"));
	}

	@Test
	void productTableShowsSampleProductsWithCategoriesInsideLayoutWithMenu() throws Exception {
		mockMvc.perform(get("/products"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("navbar")))
				.andExpect(content().string(containsString("Chleb")))
				.andExpect(content().string(containsString("5,20")))
				.andExpect(content().string(containsString("Pieczywo")))
				.andExpect(content().string(containsString("Masło")))
				.andExpect(content().string(containsString("0,25")))
				.andExpect(content().string(containsString("Nabiał")));
	}

	@Test
	void addFormLetsUserPickCategoryFromList() throws Exception {
		mockMvc.perform(get("/products/add"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("<select name=\"categoryId\" required>")))
				.andExpect(content().string(containsString("Pieczywo")))
				.andExpect(content().string(containsString("Mięso")));
	}

	@Test
	void addingProductStoresItWithChosenCategory() throws Exception {
		Category drinks = categoryRepository.save(new Category("Napoje", "T1"));

		mockMvc.perform(post("/products/add")
						.param("name", "Sok")
						.param("weight", "1")
						.param("price", "4.50")
						.param("index", "3001")
						.param("categoryId", String.valueOf(drinks.getId())))
				.andExpect(redirectedUrl("/products"));

		Product juice = findProductByName("Sok");
		assertEquals(4.50, juice.getPrice());
		assertEquals(3001, juice.getIndex());
		assertEquals(drinks.getId(), juice.getCategory().getId());
	}

	@Test
	void addingProductIgnoresIdFromRequestAndKeepsExistingProduct() throws Exception {
		Product rice = productRepository.save(new Product("Ryż", 1, 6, 3002, anyCategory()));

		mockMvc.perform(post("/products/add")
						.param("id", String.valueOf(rice.getId()))
						.param("name", "Kasza")
						.param("weight", "1")
						.param("price", "5")
						.param("index", "3003")
						.param("categoryId", String.valueOf(anyCategory().getId())))
				.andExpect(redirectedUrl("/products"));

		assertEquals("Ryż", productRepository.findById(rice.getId()).orElseThrow().getName());
		assertTrue(findProductByName("Kasza").getId() > rice.getId());
	}

	@Test
	void addingProductToMissingCategoryReturnsNotFound() throws Exception {
		mockMvc.perform(post("/products/add")
						.param("name", "Bez kategorii")
						.param("weight", "1")
						.param("price", "1")
						.param("index", "1")
						.param("categoryId", String.valueOf(MISSING_ID)))
				.andExpect(status().isNotFound());
	}

	@Test
	void detailsShowAllProductAttributes() throws Exception {
		Category drinks = categoryRepository.save(new Category("Woda", "T2"));
		Product water = productRepository.save(new Product("Woda mineralna", 1.5, 2.25, 4321, drinks));

		mockMvc.perform(get("/products/{id}", water.getId()))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Woda mineralna")))
				.andExpect(content().string(containsString("1,50")))
				.andExpect(content().string(containsString("2,25")))
				.andExpect(content().string(containsString("4321")))
				.andExpect(content().string(containsString("Woda")));
	}

	@Test
	void editFormPreselectsCurrentCategory() throws Exception {
		Category cheeses = categoryRepository.save(new Category("Sery", "T3"));
		Product cheese = productRepository.save(new Product("Ser", 0.5, 10, 3004, cheeses));

		mockMvc.perform(get("/products/{id}/edit", cheese.getId()))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Ser")))
				.andExpect(content().string(containsString(
						"<option value=\"" + cheeses.getId() + "\" selected=\"selected\">Sery</option>")));
	}

	@Test
	void editChangesProductAttributesAndCategoryButKeepsId() throws Exception {
		Category oldCategory = categoryRepository.save(new Category("Stara", "T4"));
		Category newCategory = categoryRepository.save(new Category("Nowa", "T5"));
		Product product = productRepository.save(new Product("Ser", 0.5, 10, 3005, oldCategory));

		mockMvc.perform(post("/products/{id}/edit", product.getId())
						.param("name", "Ser żółty")
						.param("weight", "0.75")
						.param("price", "12.99")
						.param("index", "3006")
						.param("categoryId", String.valueOf(newCategory.getId())))
				.andExpect(redirectedUrl("/products"));

		Product edited = productRepository.findById(product.getId()).orElseThrow();
		assertEquals("Ser żółty", edited.getName());
		assertEquals(0.75, edited.getWeight());
		assertEquals(12.99, edited.getPrice());
		assertEquals(3006, edited.getIndex());
		assertEquals(newCategory.getId(), edited.getCategory().getId());
	}

	@Test
	void deleteRemovesProduct() throws Exception {
		Product eggs = productRepository.save(new Product("Jajka", 0.6, 9, 3007, anyCategory()));

		mockMvc.perform(post("/products/{id}/delete", eggs.getId()))
				.andExpect(redirectedUrl("/products"));

		assertTrue(productRepository.findById(eggs.getId()).isEmpty());
	}

	@Test
	void missingProductReturnsNotFound() throws Exception {
		mockMvc.perform(get("/products/{id}", MISSING_ID))
				.andExpect(status().isNotFound());
		mockMvc.perform(get("/products/{id}/edit", MISSING_ID))
				.andExpect(status().isNotFound());
		mockMvc.perform(post("/products/{id}/edit", MISSING_ID)
						.param("name", "Brak")
						.param("categoryId", String.valueOf(anyCategory().getId())))
				.andExpect(status().isNotFound());
	}

	private Category anyCategory() {
		return categoryRepository.findAll().getFirst();
	}

	private Product findProductByName(String name) {
		return productRepository.findAll().stream()
				.filter(product -> product.getName().equals(name))
				.findFirst()
				.orElseThrow();
	}
}
