# Dashboard Insights Application

A Java Spring Boot and Python application that analyses dashboard metrics,
compares Current and Previous reporting periods, and produces clear business
insights for different dashboard filters.

This submission includes:

- A Java Spring Boot API using Spring AI
- A simple Python Streamlit dashboard for visual analysis
- A CSV dataset containing six filter combinations
- A sample batch response for three filter combinations

## Assignment Coverage

The application supports the following dashboard filters:

- Season: Summer or Winter
- Cell: Cell A or Cell B
- Country: India or USA
- Supplier: Supplier 1 or Supplier 2

For each filter combination, the application:

1. Finds the matching Current record.
2. Finds the matching Previous record.
3. Compares the five required metrics.
4. Produces improvement, concern, stable, or unavailable insights.
5. Keeps the filter values associated with the generated result.

The compared metrics are:

- Total Production
- Total Revenue
- Defect Rate
- Production Efficiency
- Supplier Performance

## Project Structure

```text
dashboard-insights/
├── src/main/java/com/example/dashboardinsights/
│   ├── DashboardInsightsApplication.java
│   ├── DashboardData.java
│   ├── DashboardFilter.java
│   ├── DashboardDataLoader.java
│   ├── InsightService.java
│   ├── AiInsightGenerator.java
│   ├── InsightController.java
│   └── InsightResponse.java
├── src/main/resources/
│   ├── application.properties
│   └── dashboard_data.csv
├── dashboard.py
├── requirements.txt
├── generated-insights.json
├── pom.xml
└── README.md
```

## Technologies Used

### Java API

- Java 17
- Spring Boot 3.4
- Spring Web
- Spring AI with the OpenAI starter
- Maven

### Python Dashboard

- Python 3.12
- pandas
- Streamlit

The Java API and Python dashboard read the same CSV file. The Python dashboard
does not require the Java API to be running.

## Requirements

- Java 17
- Maven, or the included Maven wrapper
- Python 3.12 or a compatible Python version
- Internet access for dependency installation
- An OpenAI API key only when Spring AI is enabled

## Running the Java API

Open a terminal in the project folder.

### Windows

```powershell
.\mvnw.cmd spring-boot:run
```

### macOS or Linux

```bash
./mvnw spring-boot:run
```

The API starts at:

```text
http://localhost:8080
```

## Java API Endpoints

### Generate Insights for One Filter Combination

```text
GET /api/insights?season=Summer&cell=Cell%20A&country=India&supplier=Supplier%201
```

Example:

```powershell
curl.exe "http://localhost:8080/api/insights?season=Summer&cell=Cell%20A&country=India&supplier=Supplier%201"
```

### Generate Insights for Multiple Filter Combinations

```text
POST /api/insights/batch
Content-Type: application/json
```

Example request body:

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

The sample batch output is included in `generated-insights.json`.

## Running the Python Dashboard

Create a virtual environment and install dependencies:

```powershell
python -m venv .venv
.venv\Scripts\activate
python -m pip install -r requirements.txt
```

On macOS or Linux:

```bash
python -m venv .venv
source .venv/bin/activate
python -m pip install -r requirements.txt
```

Start the dashboard:

```bash
python -m streamlit run dashboard.py
```

Open:

```text
http://localhost:8501
```

The dashboard provides:

- Season, Cell, Country, and Supplier filters
- Current metric values
- Change from the Previous period
- Business insights
- A Current vs Previous comparison table
- A chart for one selected metric

## Spring AI Configuration

Spring AI is disabled by default so the application can run without an API key.
The rule-based analysis remains available and is used as the reliable fallback.

To enable Spring AI:

```powershell
$env:OPENAI_API_KEY="your-api-key"
$env:AI_INSIGHTS_ENABLED="true"
.\mvnw.cmd spring-boot:run
```

The model can be changed with:

```powershell
$env:OPENAI_MODEL="gpt-4o-mini"
```

If Spring AI is unavailable or returns unsupported output, the application
returns the rule-based insights and a warning instead of failing.

## Analysis Approach

The application calculates changes from the Previous period to the Current
period.

- Production and revenue use percentage change.
- Defect rate, efficiency, and supplier performance use point change.
- Higher production, revenue, efficiency, and supplier performance are
  treated as improvements.
- A lower defect rate is treated as an improvement.
- A missing value produces an unavailable comparison.
- A zero Previous value prevents an invalid percentage calculation.

The data loader validates:

- The expected number of CSV fields
- Missing filter values
- Current or Previous reporting period
- Invalid or negative numeric values

The service requires exactly one Current record and one Previous record for
the selected filter combination.

## Important Assumptions

- The CSV is the source of dashboard data.
- Current and Previous records are compared within the same filter
  combination.
- The supplied CSV is a sample dataset, not a production database.
- The rule-based output is the source of truth.
- Spring AI is optional and only rephrases the validated analysis.
- This is a historical comparison, not a forecasting model.

## Submission Outputs

The repository contains:

- Java source code for CSV processing and insight generation
- Spring AI integration with fallback handling
- REST endpoints for single and batch processing
- Python dashboard source code
- The provided sample dataset
- A sample generated batch response
- Execution instructions in this README

## Interview Explanation

The implementation has three simple stages:

1. `DashboardDataLoader` reads the CSV and creates Java objects.
2. `InsightService` finds the exact filter combination and calculates metric
   changes.
3. `AiInsightGenerator` optionally uses Spring AI to phrase the already
   calculated insights.

The filter values are included in every response, so each insight remains
associated with the dashboard combination that generated it.
