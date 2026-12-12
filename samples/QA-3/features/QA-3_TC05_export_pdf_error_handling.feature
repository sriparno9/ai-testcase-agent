Feature: QA-3 - Local generation error handling

  @AC8 
  Scenario: TC05 - Local generation error handling
    Given Device storage is insufficient to write a new PDF file.
    When Navigate to a populated category and tap "Export PDF"
    Then PDF generation attempts and fails within 3 seconds due to storage limitation.
    When Observe UI response
    Then An error banner is shown with text "${ErrorBannerText}".
    Then No PDF file appears in the share dialog.
    Then All existing expense entries remain unchanged.
