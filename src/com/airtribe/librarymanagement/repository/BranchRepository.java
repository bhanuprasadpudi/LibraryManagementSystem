package com.airtribe.librarymanagement.repository;

import com.airtribe.librarymanagement.exception.InvalidOperationException;
import com.airtribe.librarymanagement.model.LibraryBranch;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BranchRepository {
    private final Map<String, LibraryBranch> branchesById = new HashMap<>();

    public void add(LibraryBranch branch) {
        if (branch == null) {
            throw new IllegalArgumentException("Branch cannot be null");
        }
        if (branchesById.containsKey(branch.getBranchId())) {
            throw new InvalidOperationException("Branch with ID " + branch.getBranchId() + " already exists.");
        }
        branchesById.put(branch.getBranchId(), branch);
    }

    public LibraryBranch findById(String branchId) {
        return branchesById.get(branchId);
    }

    public boolean existsById(String branchId) {
        return branchesById.containsKey(branchId);
    }

    public List<LibraryBranch> findAll() {
        return new ArrayList<>(branchesById.values());
    }
}