# AI Test Case Agent

AI Test Case Agent uses Groq-hosted language models to turn Jira issues or product-requirements PDFs into structured test cases. It can generate test steps, test data, and Cucumber feature files.

## Requirements

- Docker, or Java 21 and Maven 3.9+ to run locally
- A valid [Groq API key](https://console.groq.com/keys)
- Jira Cloud credentials if you want to generate tests from Jira:
  - Jira site URL, such as `https://your-site.atlassian.net`
  - Atlassian account email
  - Jira API token

## Configure credentials

The application reads credentials from environment variables:

| Variable | Required for | Description |
| --- | --- | --- |
| `GROQ_API_KEY` | All runs | Active Groq API key |
| `JIRA_BASE_URL` | Jira input | Jira Cloud site URL |
| `JIRA_EMAIL` | Jira input | Atlassian account email |
| `JIRA_API_TOKEN` | Jira input | Jira API token |

Do not use placeholder values such as `your_groq_key`; requests will fail authentication. Keep real credentials private and do not commit them to the repository.

## Run with Docker

Build the image from the repository root:

```powershell
docker build -t ai-testcase-agent .
```

Set your credentials in PowerShell, replacing the example values:

```powershell
$env:GROQ_API_KEY = "<your-active-Groq-key>"
$env:JIRA_BASE_URL = "https://<your-site>.atlassian.net"
$env:JIRA_EMAIL = "<your-Atlassian-email>"
$env:JIRA_API_TOKEN = "<your-Jira-API-token>"
```

Generate tests for a Jira issue:

```powershell
docker run --rm -v "${PWD}/output:/app/output" `
  -e GROQ_API_KEY -e JIRA_BASE_URL -e JIRA_EMAIL -e JIRA_API_TOKEN `
  ai-testcase-agent "Generate tests for Jira ticket QA-1"
```

For a PDF, put the file in an `input` folder in the repository, mount that folder into the container, and give the container path in your prompt:

```powershell
docker run --rm `
  -v "${PWD}/input:/app/input" `
  -v "${PWD}/output:/app/output" `
  -e GROQ_API_KEY `
  ai-testcase-agent "Generate tests for /app/input/product-requirements.pdf"
```

The application writes generated files under `output/Generated/<requirement-id>/`.

## Run locally

Build the executable JAR:

```powershell
mvn clean package
```

Set the environment variables above in your shell, then run either:

```powershell
java -jar target/ai-testcase-agent-1.0-SNAPSHOT.jar "Generate tests for Jira ticket QA-1"
```

or pass a PDF path in the prompt:

```powershell
java -jar target/ai-testcase-agent-1.0-SNAPSHOT.jar "Generate tests for input/product-requirements.pdf"
```

When run without a prompt argument, the application asks for one interactively.

## Generated files

Each run creates a requirement-specific folder containing:

- A `.spec.txt` file with test cases, covered acceptance criteria, steps, datasets, and open questions
- One CSV per test case with `Action`, `Data`, and `Expected Result` columns
- A `dataset/` subfolder with a dataset CSV per test case
- A `features/` subfolder with a Cucumber `.feature` file per test case
