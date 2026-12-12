Feature: QA-3 - Multi‑page pagination and row integrity

  @AC5 
  Scenario: TC02 - Multi‑page pagination and row integrity
    Given User is on the Dashboard screen.
    And A category ${CategoryName} for month ${MonthYear} contains enough active transactions to require at least three PDF pages.
    When Navigate to Expense Tracker, select ${MonthYear} and ${CategoryName}
    Then Category detail screen is displayed.
    When Tap "Export PDF" button
    Then PDF generation completes and a file named "FinTrack_Report_${CategoryName}_${MonthYear}.pdf" appears in the share dialog.
    When Open the generated PDF
    Then PDF viewer displays page 1 with the correct header and "Transactions" heading.
    When For each page (1..N) verify header and heading
    Then Every page repeats the header with "FinTrack", "Monthly Expense Report", and export date.
    Then Each page shows the "Transactions" heading.
    Then Only page 1 contains the "Summary" block.
    When Scroll through all pages and record transaction rows
    Then No transaction row is split across a page break.
    Then All rows appear exactly once.
    Then No row is omitted or duplicated.
    Then Total number of rows equals the count of active transactions.
