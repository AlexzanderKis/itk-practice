package org.example;

import java.util.Objects;

public record ProductInfo(String name, double price, String description, double rating) {

    @Override
    public String toString() {
        return "ProductInfo{name='" + name + "', price=" + price
                + ", description='" + description + "', rating=" + rating + "}";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof ProductInfo(String name1, double price1, String description1, double rating1))) return false;
        return Double.compare(price1, price) == 0
                && Double.compare(rating1, rating) == 0
                && Objects.equals(name, name1)
                && Objects.equals(description, description1);
    }
}