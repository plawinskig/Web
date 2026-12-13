package com.example.products;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProductServiceTest {
	private final ProductService productService = new ProductService();

	@Test
	void addRejectsProductWithExistingIdAndKeepsOriginal() {
		boolean isAdded = productService.add(new Product(1, "Duplikat", 1, 1, 1, "Test"));

		assertFalse(isAdded);
		assertEquals("Chleb", productService.findById(1).orElseThrow().getName());
	}

	@Test
	void addStoresProductWithNewId() {
		boolean isAdded = productService.add(new Product(3, "Mleko", 1, 3.50, 1003, "Nabiał"));

		assertTrue(isAdded);
		assertEquals(3, productService.findAll().size());
		assertEquals("Mleko", productService.findById(3).orElseThrow().getName());
	}

	@Test
	void updateReplacesProductWithSameId() {
		productService.update(new Product(1, "Chleb żytni", 0.8, 6.40, 1001, "Pieczywo"));

		assertEquals("Chleb żytni", productService.findById(1).orElseThrow().getName());
	}

	@Test
	void updateDoesNotAddMissingProduct() {
		productService.update(new Product(99, "Brak", 1, 1, 1, "Test"));

		assertTrue(productService.findById(99).isEmpty());
	}

	@Test
	void deleteRemovesProduct() {
		productService.delete(2);

		assertTrue(productService.findById(2).isEmpty());
	}
}
