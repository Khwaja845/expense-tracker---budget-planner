package com.expensetracker.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import com.expensetracker.model.Budget;
import com.expensetracker.model.Expense;
import com.expensetracker.repository.BudgetRepository;
import com.expensetracker.repository.ExpenseRepository;

@Controller
public class ExpenseController {

    @Autowired
    private ExpenseRepository expenseRepo;

    @Autowired
    private BudgetRepository budgetRepo;

    // Dashboard
    @GetMapping("/")
    public String dashboard(Model model) {
        List<Expense> expenses = expenseRepo.findAll();
        List<Budget> budgets = budgetRepo.findAll();

        Map<String, Double> totals = new HashMap<>();
        for (Expense e : expenses) {
            totals.merge(e.getCategory(), e.getAmount(), Double::sum);
        }

        Map<String, String> alerts = new HashMap<>();
        for (Budget b : budgets) {
            double spent = totals.getOrDefault(b.getCategory(), 0.0);
            alerts.put(b.getCategory(), spent > b.getBudgetLimit() ? "⚠ Over budget!" : "✅ Within budget");
        }

        model.addAttribute("expenses", expenses);
        model.addAttribute("budgets", budgets);
        model.addAttribute("alerts", alerts);
        return "index";
    }

    // Add Expense
    @GetMapping("/add")
    public String showAddExpenseForm(Model model) {
        model.addAttribute("expense", new Expense());
        return "add-expense";
    }

    @PostMapping("/add")
    public String saveExpense(@ModelAttribute Expense expense) {
        expenseRepo.save(expense);
        return "redirect:/";
    }

    // Edit Expense
    @GetMapping("/edit-expense/{id}")
    public String showEditExpenseForm(@PathVariable Long id, Model model) {
        Expense expense = expenseRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("Invalid expense ID"));
        model.addAttribute("expense", expense);
        return "edit-expense";
    }

    @PostMapping("/update-expense/{id}")
    public String updateExpense(@PathVariable Long id, @ModelAttribute Expense expense) {
        expense.setId(id);
        expenseRepo.save(expense);
        return "redirect:/";
    }

    // Delete Expense
    @GetMapping("/delete-expense/{id}")
    public String deleteExpense(@PathVariable Long id) {
        expenseRepo.deleteById(id);
        return "redirect:/";
    }

    // Add Budget
    @GetMapping("/budget")
    public String showAddBudgetForm(Model model) {
        model.addAttribute("budget", new Budget());
        return "add-budget";
    }

    @PostMapping("/budget")
    public String saveBudget(@ModelAttribute Budget budget) {
        budgetRepo.save(budget);
        return "redirect:/";
    }

    // Edit Budget
    @GetMapping("/edit-budget/{id}")
    public String showEditBudgetForm(@PathVariable Long id, Model model) {
        Budget budget = budgetRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("Invalid budget ID"));
        model.addAttribute("budget", budget);
        return "edit-budget";
    }

    @PostMapping("/update-budget/{id}")
    public String updateBudget(@PathVariable Long id, @ModelAttribute Budget budget) {
        budget.setId(id);
        budgetRepo.save(budget);
        return "redirect:/";
    }

    // Delete Budget
    @GetMapping("/delete-budget/{id}")
    public String deleteBudget(@PathVariable Long id) {
        budgetRepo.deleteById(id);
        return "redirect:/";
    }
}
