from pathlib import Path

import pandas as pd
import streamlit as st


DATA_FILE = Path(__file__).parent / "src" / "main" / "resources" / "dashboard_data.csv"

METRICS = [
    ("total_production", "Total Production", "production"),
    ("total_revenue", "Total Revenue", "revenue"),
    ("defect_rate", "Defect Rate", "defect"),
    ("production_efficiency", "Production Efficiency", "efficiency"),
    ("supplier_performance", "Supplier Performance", "supplier"),
]


def load_data():
    data = pd.read_csv(DATA_FILE)
    return data


def get_selected_data(data, season, cell, country, supplier):
    selected = data[
        (data["season"] == season)
        & (data["cell"] == cell)
        & (data["country"] == country)
        & (data["supplier"] == supplier)
    ]

    current = selected[selected["period"] == "Current"]
    previous = selected[selected["period"] == "Previous"]

    if len(current) != 1 or len(previous) != 1:
        return None, None

    return current.iloc[0], previous.iloc[0]


def make_insight(metric_name, current, previous, metric_type):
    if pd.isna(current) or pd.isna(previous):
        return f"{metric_name} comparison is unavailable because one value is missing."

    difference = current - previous
    if difference == 0:
        return f"{metric_name} remained stable at {current:.2f}."

    if metric_type in ("production", "revenue"):
        if previous == 0:
            return (
                f"{metric_name} percentage comparison is unavailable "
                "because the previous value is zero."
            )
        change = abs(difference / previous * 100)
        change_text = f"{change:.2f}%"
    else:
        change = abs(difference)
        change_text = f"{change:.2f} points"

    direction = "increased" if difference > 0 else "decreased"

    if metric_type == "defect":
        is_improvement = difference < 0
    else:
        is_improvement = difference > 0

    result = "an improvement" if is_improvement else "a concern"
    return (
        f"{metric_name} {direction} by {change_text} "
        f"from {previous:.2f} to {current:.2f}. This is {result}."
    )


st.set_page_config(page_title="Dashboard Insights", layout="wide")
st.title("Dashboard Insights")
st.write("Compare Current and Previous business metrics for one filter combination.")

data = load_data()

season = st.sidebar.selectbox("Season", sorted(data["season"].unique()))
cell = st.sidebar.selectbox("Cell", sorted(data["cell"].unique()))
country = st.sidebar.selectbox("Country", sorted(data["country"].unique()))
supplier = st.sidebar.selectbox("Supplier", sorted(data["supplier"].unique()))

current, previous = get_selected_data(data, season, cell, country, supplier)

if current is None:
    st.error("No complete Current/Previous pair was found for these filters.")
else:
    st.subheader(f"{season} | {cell} | {country} | {supplier}")

    columns = st.columns(5)
    for index, (column_name, metric_name, metric_type) in enumerate(METRICS):
        current_value = current[column_name]
        previous_value = previous[column_name]

        if pd.isna(current_value) or pd.isna(previous_value):
            delta = "Missing"
        else:
            delta = f"{current_value - previous_value:.2f}"

        columns[index].metric(
            metric_name,
            f"{current_value:.2f}" if not pd.isna(current_value) else "Missing",
            delta,
        )

    st.subheader("Business Insights")
    for column_name, metric_name, metric_type in METRICS:
        insight = make_insight(
            metric_name,
            current[column_name],
            previous[column_name],
            metric_type,
        )
        st.write("- " + insight)

    comparison = pd.DataFrame(
        {
            "Metric": [metric_name for _, metric_name, _ in METRICS],
            "Previous": [previous[column_name] for column_name, _, _ in METRICS],
            "Current": [current[column_name] for column_name, _, _ in METRICS],
        }
    )
    comparison["Change"] = comparison["Current"] - comparison["Previous"]

    st.subheader("Current vs Previous")
    st.dataframe(comparison, use_container_width=True, hide_index=True)

    metric_for_chart = st.selectbox(
        "Choose a metric for the chart",
        [metric_name for _, metric_name, _ in METRICS],
    )
    chart_row = comparison[comparison["Metric"] == metric_for_chart]
    st.bar_chart(chart_row.set_index("Metric")[["Previous", "Current"]])
