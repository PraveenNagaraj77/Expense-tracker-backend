
package com.praveen.expensetracker.service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.stereotype.Service;

import com.praveen.expensetracker.dto.ExpenseDTO;
import com.praveen.expensetracker.dto.IncomeDTO;
import com.praveen.expensetracker.dto.RecentTransactionDTO;
import com.praveen.expensetracker.entity.ProfileEntity;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final IncomeService incomeService;
    private final ExpenseService expenseService;
    private final ProfileService profileService;

    public Map<String, Object> getDashboardData() {
        ProfileEntity profile = profileService.getCurrentProfile();
        Long profileId = profile.getId();

        Map<String, Object> returnValue = new LinkedHashMap<>();

        // Fetch dashboard data using the existing profile ID
        List<IncomeDTO> latestIncomes =
                incomeService.getLatest5IncomesByProfileId(profileId);

        List<ExpenseDTO> latestExpenses =
                expenseService.getLatest5ExpensesByProfileId(profileId);

        BigDecimal totalIncome =
                incomeService.getTotalIncomeByProfileId(profileId);

        BigDecimal totalExpense =
                expenseService.getTotalExpenseByProfileId(profileId);

        // Calculate balance
        BigDecimal safeIncome = totalIncome != null ? totalIncome : BigDecimal.ZERO;
        BigDecimal safeExpense = totalExpense != null ? totalExpense : BigDecimal.ZERO;
        BigDecimal totalBalance = safeIncome.subtract(safeExpense);

        // Map income transactions
        Stream<RecentTransactionDTO> incomeStream = latestIncomes.stream()
                .map(income -> RecentTransactionDTO.builder()
                        .id(income.getId())
                        .profileId(profileId)
                        .icon(income.getIcon())
                        .name(income.getName())
                        .amount(income.getAmount())
                        .date(income.getDate())
                        .createdAt(income.getCreatedAt())
                        .updatedAt(income.getUpdatedAt())
                        .type("income")
                        .build());

        // Map expense transactions
        Stream<RecentTransactionDTO> expenseStream = latestExpenses.stream()
                .map(expense -> RecentTransactionDTO.builder()
                        .id(expense.getId())
                        .profileId(profileId)
                        .icon(expense.getIcon())
                        .name(expense.getName())
                        .amount(expense.getAmount())
                        .date(expense.getDate())
                        .createdAt(expense.getCreatedAt())
                        .updatedAt(expense.getUpdatedAt())
                        .type("expense")
                        .build());

        // Merge and sort transactions
        List<RecentTransactionDTO> recentTransactions =
                Stream.concat(incomeStream, expenseStream)
                        .sorted(Comparator.comparing(RecentTransactionDTO::getDate).reversed())
                        .collect(Collectors.toList());

        // Dashboard response
        returnValue.put("totalIncome", safeIncome);
        returnValue.put("totalExpense", safeExpense);
        returnValue.put("totalBalance", totalBalance);
        returnValue.put("recent5Incomes", latestIncomes);
        returnValue.put("recent5Expenses", latestExpenses);
        returnValue.put("recentTransactions", recentTransactions);

        return returnValue;
    }
}
