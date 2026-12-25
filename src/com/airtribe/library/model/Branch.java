package com.airtribe.library.model;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Represents a physical library branch with its own book copy inventory.
 */
public class Branch {
    private final String branchId;
    private String name;
    private String location;
    private final Map<String, Integer> branchInventory;

    public Branch(String branchId, String name, String location) {
        this.branchId = branchId;
        this.name = name;
        this.location = location;
        this.branchInventory = new HashMap<>();
    }

    public String getBranchId() {
        return branchId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public Map<String, Integer> getBranchInventory() {
        return Collections.unmodifiableMap(branchInventory);
    }

    public void addBookCopy(String isbn, int count) {
        if (count <= 0) {
            return;
        }
        branchInventory.put(isbn, branchInventory.getOrDefault(isbn, 0) + count);
    }

    public boolean removeBookCopy(String isbn, int count) {
        int current = branchInventory.getOrDefault(isbn, 0);
        if (count <= 0 || current < count) {
            return false;
        }
        int remaining = current - count;
        if (remaining == 0) {
            branchInventory.remove(isbn);
        } else {
            branchInventory.put(isbn, remaining);
        }
        return true;
    }

    public int getCopyCount(String isbn) {
        return branchInventory.getOrDefault(isbn, 0);
    }

    @Override
    public String toString() {
        return String.format("Branch[id=%s, name='%s', location='%s', titles=%d]",
                branchId, name, location, branchInventory.size());
    }
}
