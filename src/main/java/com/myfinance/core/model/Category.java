package com.myfinance.core.model;

import java.util.Objects;

public class Category {

    private String name;
    private Double budget;

    public Category(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    void setName(String name) {
        this.name = name;
    }

    public Double getBudget() {
        return budget;
    }

    public void setBudget(Double budget) {
        this.budget = budget;
    }

    public boolean hasBudget() {
        return budget != null;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Category category = (Category) o;
        return Objects.equals(name, category.name) && Objects.equals(budget, category.budget);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, budget);
    }
}
