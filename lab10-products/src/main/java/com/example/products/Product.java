package com.example.products;

public class Product {
	private long id;
	private String name;
	private double weight;
	private double price;
	private int index;
	private String category;

	public Product() {
	}

	public Product(long id, String name, double weight, double price, int index, String category) {
		this.id = id;
		this.name = name;
		this.weight = weight;
		this.price = price;
		this.index = index;
		this.category = category;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public double getWeight() {
		return weight;
	}

	public void setWeight(double weight) {
		this.weight = weight;
	}

	public double getPrice() {
		return price;
	}

	public void setPrice(double price) {
		this.price = price;
	}

	public int getIndex() {
		return index;
	}

	public void setIndex(int index) {
		this.index = index;
	}

	public String getCategory() {
		return category;
	}

	public void setCategory(String category) {
		this.category = category;
	}
}
