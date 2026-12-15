package com.fitzone.oop;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Demonstrates Java Collections Framework (ArrayList, HashMap), Comparator sorting,
 * ID search, and looping over an array of objects (BCSOO307 Part A-2, A-5, A-6).
 */
public class GymStoreCatalog {

    public static class SupplementProduct {
        private final int id;
        private final String name;
        private final double price;

        public SupplementProduct(int id, String name, double price) {
            this.id = id;
            this.name = name;
            this.price = price;
        }

        public int getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public double getPrice() {
            return price;
        }

        @Override
        public String toString() {
            return "ID: " + id + ", Name: " + name + ", Price: " + price;
        }
    }

    private final List<SupplementProduct> products = new ArrayList<>();
    private final Map<Integer, SupplementProduct> productIndex = new HashMap<>();

    public void addProduct(SupplementProduct product) {
        products.add(product);
        productIndex.put(product.getId(), product);
    }

    public boolean removeById(int id) {
        productIndex.remove(id);
        return products.removeIf(p -> p.getId() == id);
    }

    public SupplementProduct findById(int id) {
        return productIndex.get(id);
    }

    public List<SupplementProduct> getAllSortedByName() {
        List<SupplementProduct> copy = new ArrayList<>(products);
        copy.sort(Comparator.comparing(SupplementProduct::getName));
        return copy;
    }

    public List<SupplementProduct> getAllSortedByPrice() {
        List<SupplementProduct> copy = new ArrayList<>(products);
        copy.sort(Comparator.comparingDouble(SupplementProduct::getPrice));
        return copy;
    }

    /**
     * Demonstrates storing objects in a fixed-size array and iterating with a for loop.
     */
    public SupplementProduct[] toArraySnapshot() {
        SupplementProduct[] arr = new SupplementProduct[products.size()];
        for (int i = 0; i < products.size(); i++) {
            arr[i] = products.get(i);
        }
        return arr;
    }
}
