Feature: QA-3 - Export button disabled and empty‑state message for empty category

  @AC7 
  Scenario: TC04 - Export button disabled and empty‑state message for empty category
    Given User navigates to a category ${CategoryName} for month ${MonthYear} that has zero active transactions.
    When Open Expense Tracker, select ${MonthYear} and ${CategoryName}
    Then Category detail screen appears with a list area showing no transactions.
    When Verify "Export PDF" button state
    Then "Export PDF" button is disabled (grayed out, not clickable).
    When Verify empty‑state message
    Then Message "No expenses recorded for this period." is displayed prominently.
