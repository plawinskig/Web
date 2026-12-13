package com.example.products;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Fills an empty database with the sample categories and products from the assignment. */
@Component
public class SampleDataLoader implements CommandLineRunner {
	private final CategoryRepository categoryRepository;
	private final ProductRepository productRepository;

	public SampleDataLoader(CategoryRepository categoryRepository, ProductRepository productRepository) {
		this.categoryRepository = categoryRepository;
		this.productRepository = productRepository;
	}

	@Override
	public void run(String... args) {
		// The database is kept in a file, so the samples are added only on the first start.
		if (categoryRepository.count() > 0) {
			return;
		}
		Category bread = categoryRepository.save(new Category("Pieczywo", "K1"));
		Category dairy = categoryRepository.save(new Category("Nabiał", "K2"));
		categoryRepository.save(new Category("Mięso", "K3"));

		productRepository.save(new Product("Chleb", 1.0, 5.20, 1001, bread));
		productRepository.save(new Product("Masło", 0.25, 7.00, 1002, dairy));
	}
}
