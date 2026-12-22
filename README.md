# AI-Powered Dashboard Insights

A simple Java Spring Boot application that reads dashboard data from a CSV file,
compares Current and Previous records, and creates business insights. Spring AI
is used for optional AI wording. A rule-based analysis remains the reliable
fallback.

## What the application does

- Reads `src/main/resources/dashboard_data.csv`.
- Matches records using Season, Cell, Country, and Supplier.
- Finds exactly one Current record and one Previous record.
- Compares:
  - Total Production
  - Total Revenue
  - Defect Rate
  - Production Efficiency
  - Supplier Performance
- Produces a separate insight for each metric.
- Supports one filter combination or a batch of combinations.
- Handles a missing metric by reporting that comparison is unavailable.

## Project structure

```text
src/main/java/com/example/dashboardinsights/
├── DashboardInsightsApplication.java # Starts Spring Boot
├── DashboardData.java               # One CSV row
├── DashboardFilter.java             # Four dashboard filters
├── DashboardDataLoader.java         # Reads and validates the CSV
├── InsightService.java              # Matches records and performs analysis
├── AiInsightGenerator.java          # Optional Spring AI integration
├── InsightController.java           # REST endpoints
└── InsightResponse.java             # API response

src/main/resources/
├── application.properties
└── dashboard_data.csv

dashboard.py                       # Simple Python dashboard
requirements.txt                   # Python dashboard dependencies
```

The project intentionally keeps only the dependencies required for dashboard
insights. This makes the solution easy to understand and explain.

## Requirements

- Java 17
- Maven (the included `mvnw.cmd` wrapper can be used)
- Python 3.12 for the optional dashboard
- Internet access for Maven dependencies
- An OpenAI API key only if AI generation is enabled

## Run the application

From the project folder:

```powershell
$env:JAVA_HOME="C:\Path\To\jdk-17"
.\mvnw.cmd spring-boot:run
```

The application starts at `http://localhost:8080`.

## Run the Python dashboard

The Python dashboard is a separate, simple visual interface for the same CSV
dataset. It is useful for a Junior Data Analyst demonstration and does not
require the Java API to be running.

Install the Python dependencies:

```powershell
python -m pip install -r requirements.txt
```

If `python` is not recognized in PowerShell, use the installed Python path:

```powershell
& "C:\Users\Akash\AppData\Local\Programs\Python\Python312\python.exe" -m pip install -r requirements.txt
```

Start the dashboard:

```powershell
python -m streamlit run dashboard.py
```

Or with the direct Python path:

```powershell
& "C:\Users\Akash\AppData\Local\Programs\Python\Python312\python.exe" -m streamlit run dashboard.py
```

Open `http://localhost:8501` in a browser. Use the sidebar to select Season,
Cell, Country, and Supplier. The dashboard shows:

- Current values for all five metrics
- Changes from the Previous period
- Simple business insights
- A Current vs Previous comparison table

The Python dashboard uses the same `dashboard_data.csv` file as the Java API.
Missing values are shown as `Missing`, and the insight explains that the
comparison is unavailable.

## Junior Data Analyst profile

This Python dashboard demonstrates skills that are relevant to a Junior Data
Analyst role:

- Reading and cleaning CSV data with pandas
- Selecting filters and comparing periods
- Calculating change and percentage change
- Creating metrics, charts, and a comparison table
- Writing simple business insights from the results
- Handling missing values without inventing a result

The Java application demonstrates the Spring Boot and Spring AI requirements.
The Python dashboard is the visual reporting part of the project.

## API endpoints

### Generate one insight

```text
GET /api/insights?season=Summer&cell=Cell%20A&country=India&supplier=Supplier%201
```

Example PowerShell:

```powershell
curl.exe "http://localhost:8080/api/insights?season=Summer&cell=Cell%20A&country=India&supplier=Supplier%201"
```

### Generate a batch

```text
POST /api/insights/batch
Content-Type: application/json
```

Request body:

```json
[
  {
    "season": "Summer",
    "cell": "Cell A",
    "country": "India",
    "supplier": "Supplier 1"
  },
  {
    "season": "Winter",
    "cell": "Cell B",
    "country": "USA",
    "supplier": "Supplier 2"
  },
  {
    "season": "Winter",
    "cell": "Cell B",
    "country": "India",
    "supplier": "Supplier 1"
  }
]
```

The actual batch response generated from the provided dataset is saved in
`generated-insights.json`.

## Spring AI configuration

AI generation is disabled by default so the project can run without an API key.
The rule-based analysis is always available.

To enable Spring AI:

```powershell
$env:OPENAI_API_KEY="your-api-key"
$env:AI_INSIGHTS_ENABLED="true"
.\mvnw.cmd spring-boot:run
```

The optional model can be changed with `OPENAI_MODEL`.

If Spring AI is unavailable or its response is not supported by the known
dashboard metrics, the application uses rule-based insights and returns a
warning. This prevents a failed external call from breaking the dashboard.

## Analysis approach

For production, revenue, efficiency, and supplier performance, an increase is
treated as an improvement. For defect rate, a decrease is treated as an
improvement.

- Production and revenue use percentage change.
- Defect rate, efficiency, and supplier performance use point change.
- A missing current or previous value produces an unavailable comparison.
- The CSV parser rejects invalid numeric values and invalid reporting periods.
- Each filter combination must have exactly one Current and one Previous row.

This is deliberately simple and explainable. It is not a complex forecasting
model; it focuses on clear historical comparison.

## Interview explanation

The application has three main parts:

1. `DashboardDataLoader` reads the CSV and converts rows into Java objects.
2. `InsightService` finds the exact Current and Previous records and calculates
   changes.
3. `AiInsightGenerator` optionally uses Spring AI to phrase insights. The
   rule-based output is the source of truth and is used as a fallback.

The filter fields are kept in every response, so the generated insight remains
associated with the dashboard combination that produced it.
