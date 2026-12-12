Feature: QA-3 - Footer, page numbering and filename validation

  @AC6 
  Scenario: TC03 - Footer, page numbering and filename validation
    Given User has generated a PDF for category ${CategoryName} in month ${MonthYear}.
    When Open the PDF from the device share dialog
    Then PDF viewer displays the document with at least one page.
    When Verify footer on each page
    Then Footer contains the disclaimer "This summary is generated locally for personal reference only." and a page counter formatted as "Page X of Y" where X increments per page and Y equals total page count.
    When Check the saved filename
    Then Filename matches pattern ${FilenamePattern}.
    Then Normalized category part has spaces/special characters replaced by "_", consecutive underscores collapsed, and is truncated to 40 characters.
    Then Example: "FinTrack_Report_Food_Dining_${CurrentDate}.pdf"
