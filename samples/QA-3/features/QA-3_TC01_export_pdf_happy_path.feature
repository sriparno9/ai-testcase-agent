Feature: QA-3 - Export PDF happy‑path for a category with transactions

  @AC1 @AC2 @AC3 @AC4 
  Scenario: TC01 - Export PDF happy‑path for a category with transactions
    Given User is logged in and on the Dashboard screen.
    And At least one expense category contains active entries for the selected month.
    And Deleted entries exist in the same category.
    When Tap ${ExpenseTrackerButton}
    Then Navigates to the Expense Tracker screen.
    When Select month ${MonthYear}
    Then Month picker shows ${MonthYear} as selected.
    When Select category ${CategoryName}
    Then Category list highlights ${CategoryName}.
    When Verify that the "Export PDF" button is enabled
    Then "Export PDF" button is clickable.
    When Tap "Export PDF" button
    Then A progress indicator appears and PDF generation completes within 5 seconds.
    When Open the generated PDF from the share dialog
    Then PDF opens in a viewer. Page 1 header contains:
    Then - "FinTrack"
    Then - "Monthly Expense Report"
    Then - "Exported on ${ExportDate}"
    When Verify first‑page summary block
    Then Summary title "Summary" is displayed.
    Then Total line shows "Total: ${TotalSpent}" matching the sum of all active entries for ${CategoryName} in ${MonthYear}.
    Then Transaction count line shows "${TransactionCount} transaction${TransactionCountPlural}" where ${TransactionCountPlural} is "" for 1 and "s" for >1.
    When Verify transaction list under heading "Transactions"
    Then All active entries appear in newest‑first order.
    Then Each row shows Date, Merchant Name, Note, Amount.
    Then Notes that are long wrap onto multiple lines without truncation.
    Then No deleted entries are present.
    Then Number of rows equals ${TransactionCount}.
