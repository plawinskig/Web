package com.example.products;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentSkipListMap;

@Service
public class ProductService {
	// Keyed by id so ids stay unique; sorted by id for the table and safe for concurrent requests.
	private final Map<Long, Product> products = new ConcurrentSkipListMap<>();

	public ProductService() {
		add(new Product(1, "Chleb", 1.0, 5.20, 1001, "Pieczywo"));
		add(new Product(2, "Masło", 0.25, 7.00, 1002, "Nabiał"));
	}

	public List<Product> findAll() {
		return List.copyOf(products.values());
	}

	public Optional<Product> findById(long id) {
		return Optional.ofNullable(products.get(id));
	}

	/**
	 * Adds the product unless its id is already taken.
	 *
	 * @return true if the product was added, false if a product with the same id exists
	 */
	public boolean add(Product product) {
		return products.putIfAbsent(product.getId(), product) == null;
	}

	/** Replaces the product with the same id; does nothing if there is no such product. */
	public void update(Product product) {
		products.replace(product.getId(), product);
	}

	public void delete(long id) {
		products.remove(id);
	}
}
