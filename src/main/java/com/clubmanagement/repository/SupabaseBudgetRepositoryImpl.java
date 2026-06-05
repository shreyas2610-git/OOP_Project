package com.clubmanagement.repository;

import com.clubmanagement.model.Budget;
import org.springframework.stereotype.Repository;

@Repository
public class SupabaseBudgetRepositoryImpl extends BaseSupabaseRepository<Budget, Long> implements BudgetRepository {

    public SupabaseBudgetRepositoryImpl() {
        super(Budget.class, Budget[].class, "budgets");
    }
}
