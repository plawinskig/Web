package com.example.products;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// The Spring context (and the in-memory products) is shared between tests,
// so seeded products 1 and 2 are only read and each changing test uses its own id.
@SpringBootTest
@AutoConfigureMockMvc
class ProductControllerTest {
	@Autowired
	private MockMvc mockMvc;

	@Test
	void rootRedirectsToProductTable() throws Exception {
		mockMvc.perform(get("/"))
				.andExpect(redirectedUrl("/products"));
	}

	@Test
	void productTableShowsSeededProductsInsideLayoutWithMenu() throws Exception {
		mockMvc.perform(get("/products"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("navbar")))
				.andExpect(content().string(containsString("Chleb")))
				.andExpect(content().string(containsString("5,20")))
				.andExpect(content().string(containsString("Masło")))
				.andExpect(content().string(containsString("0,25")));
	}

	@Test
	void addFormRenders() throws Exception {
		mockMvc.perform(get("/products/add"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("name=\"category\"")));
	}

	@Test
	void addingProductWithNewIdRedirectsToTable() throws Exception {
		postNewProduct(100, "Mleko")
				.andExpect(redirectedUrl("/products"));

		mockMvc.perform(get("/products"))
				.andExpect(content().string(containsString("Mleko")));
	}

	@Test
	void addingProductWithExistingIdShowsErrorAndKeepsOriginal() throws Exception {
		postNewProduct(1, "Duplikat")
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Produkt o Id 1 już istnieje.")));

		mockMvc.perform(get("/products/1"))
				.andExpect(content().string(containsString("Chleb")))
				.andExpect(content().string(not(containsString("Duplikat"))));
	}

	@Test
	void detailsShowAllProductAttributes() throws Exception {
		mockMvc.perform(get("/products/1"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Chleb")))
				.andExpect(content().string(containsString("1001")))
				.andExpect(content().string(containsString("Pieczywo")));
	}

	@Test
	void editChangesProductButKeepsId() throws Exception {
		postNewProduct(200, "Ser");

		mockMvc.perform(get("/products/200/edit"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Ser")));

		mockMvc.perform(post("/products/200/edit")
						.param("name", "Ser żółty")
						.param("weight", "0.5")
						.param("price", "12.99")
						.param("index", "2000")
						.param("category", "Nabiał"))
				.andExpect(redirectedUrl("/products"));

		mockMvc.perform(get("/products/200"))
				.andExpect(content().string(containsString("Ser żółty")))
				.andExpect(content().string(containsString("12,99")));
	}

	@Test
	void deleteRemovesProduct() throws Exception {
		postNewProduct(300, "Jajka");

		mockMvc.perform(post("/products/300/delete"))
				.andExpect(redirectedUrl("/products"));

		mockMvc.perform(get("/products/300"))
				.andExpect(status().isNotFound());
	}

	@Test
	void missingProductReturnsNotFound() throws Exception {
		mockMvc.perform(get("/products/999"))
				.andExpect(status().isNotFound());
		mockMvc.perform(get("/products/999/edit"))
				.andExpect(status().isNotFound());
	}

	private ResultActions postNewProduct(long id, String name) throws Exception {
		return mockMvc.perform(post("/products/add")
				.param("id", String.valueOf(id))
				.param("name", name)
				.param("weight", "1")
				.param("price", "1")
				.param("index", "1")
				.param("category", "Test"));
	}
}
