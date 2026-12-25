package com.airtribe.library.service;

import com.airtribe.library.exception.BookUnavailableException;
import com.airtribe.library.model.Branch;
import com.airtribe.library.util.LoggerUtil;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

/**
 * Manages multiple library branches and inter-branch book transfers.
 */
public class BranchService {
    private static final Logger LOGGER = LoggerUtil.getLogger(BranchService.class);

    private final Map<String, Branch> branches = new HashMap<>();
    private final InventoryService inventoryService;

    public BranchService(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    public void addBranch(Branch branch) {
        if (branch == null) {
            throw new IllegalArgumentException("Branch cannot be null.");
        }
        branches.put(branch.getBranchId(), branch);
        LOGGER.info("Added branch: " + branch.getName() + " (" + branch.getBranchId() + ")");
    }

    public Branch getBranchById(String branchId) {
        Branch branch = branches.get(branchId);
        if (branch == null) {
            throw new IllegalArgumentException("Branch not found with ID: " + branchId);
        }
        return branch;
    }

    public Collection<Branch> getAllBranches() {
        return Collections.unmodifiableCollection(branches.values());
    }

    public void assignBookToBranch(String branchId, String isbn, int count) {
        inventoryService.getBookByIsbn(isbn);
        Branch branch = getBranchById(branchId);
        branch.addBookCopy(isbn, count);
        LOGGER.info("Assigned " + count + " copy(ies) of ISBN " + isbn + " to branch " + branch.getName());
    }

    public void transferBook(String fromBranchId, String toBranchId, String isbn, int count) {
        if (count <= 0) {
            throw new IllegalArgumentException("Transfer count must be positive.");
        }
        inventoryService.getBookByIsbn(isbn);
        Branch source = getBranchById(fromBranchId);
        Branch destination = getBranchById(toBranchId);

        if (!source.removeBookCopy(isbn, count)) {
            LOGGER.warning("Transfer failed. Insufficient copies of ISBN " + isbn + " at branch " + source.getName());
            throw new BookUnavailableException("Branch " + source.getName() + " does not have " + count + " copy(ies) of ISBN " + isbn);
        }

        destination.addBookCopy(isbn, count);
        LOGGER.info("Transferred " + count + " copy(ies) of ISBN " + isbn
                + " from " + source.getName() + " to " + destination.getName());
    }
}
