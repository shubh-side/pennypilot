"""
PennyPilot Airflow DAGs for scheduled data processing tasks.

DAGs:
- daily_digest: Send daily transaction digest to users
- weekly_summary: Generate and send weekly spending summaries
- monthly_budget_reset: Reset monthly budgets at the start of each month
- stale_data_cleanup: Clean up old analytics cache data
"""
from datetime import datetime, timedelta
from airflow import DAG
from airflow.operators.python import PythonOperator
from airflow.operators.empty import EmptyOperator

default_args = {
    'owner': 'pennypilot',
    'depends_on_past': False,
    'email_on_failure': False,
    'email_on_retry': False,
    'retries': 2,
    'retry_delay': timedelta(minutes=5),
}


# ── Daily Digest DAG ─────────────────────────────────────────
def send_daily_digest(**context):
    """Fetch today's transactions per user and send digest notifications."""
    import requests

    # In production, this would query the transaction service
    # and push to Kafka topic for notification-service to consume
    execution_date = context['ds']
    print(f"Sending daily digest for {execution_date}")
    # requests.post('http://notification-service:8085/internal/daily-digest', ...)


with DAG(
    'daily_transaction_digest',
    default_args=default_args,
    description='Send daily transaction summary to opted-in users',
    schedule_interval='0 21 * * *',  # 9 PM daily
    start_date=datetime(2026, 1, 1),
    catchup=False,
    tags=['pennypilot', 'notifications'],
) as daily_dag:
    start = EmptyOperator(task_id='start')
    digest = PythonOperator(task_id='send_digest', python_callable=send_daily_digest)
    end = EmptyOperator(task_id='end')
    start >> digest >> end


# ── Weekly Summary DAG ────────────────────────────────────────
def generate_weekly_summary(**context):
    """Aggregate weekly spending and send summary reports."""
    execution_date = context['ds']
    print(f"Generating weekly summary for week ending {execution_date}")
    # Query analytics-service for weekly aggregation
    # Push to Kafka for notification delivery


with DAG(
    'weekly_spending_summary',
    default_args=default_args,
    description='Generate and send weekly spending summaries every Monday',
    schedule_interval='0 8 * * 1',  # 8 AM every Monday
    start_date=datetime(2026, 1, 1),
    catchup=False,
    tags=['pennypilot', 'analytics', 'notifications'],
) as weekly_dag:
    start = EmptyOperator(task_id='start')
    summary = PythonOperator(task_id='generate_summary', python_callable=generate_weekly_summary)
    end = EmptyOperator(task_id='end')
    start >> summary >> end


# ── Monthly Budget Reset DAG ─────────────────────────────────
def reset_monthly_budgets(**context):
    """Create new budget periods for monthly budgets at month start."""
    execution_date = context['ds']
    print(f"Resetting monthly budgets for {execution_date}")
    # Call budget-service internal API to create new period entries
    # Archive previous month's budget data


with DAG(
    'monthly_budget_reset',
    default_args=default_args,
    description='Reset and create new monthly budget periods',
    schedule_interval='0 0 1 * *',  # Midnight on 1st of each month
    start_date=datetime(2026, 1, 1),
    catchup=False,
    tags=['pennypilot', 'budgets'],
) as monthly_dag:
    start = EmptyOperator(task_id='start')
    reset = PythonOperator(task_id='reset_budgets', python_callable=reset_monthly_budgets)
    end = EmptyOperator(task_id='end')
    start >> reset >> end


# ── Stale Data Cleanup DAG ───────────────────────────────────
def cleanup_stale_analytics(**context):
    """Remove expired Redis analytics cache entries older than 13 months."""
    execution_date = context['ds']
    print(f"Cleaning up stale analytics data as of {execution_date}")
    # Connect to Redis and remove keys older than retention period


with DAG(
    'stale_data_cleanup',
    default_args=default_args,
    description='Clean up stale analytics and cache data',
    schedule_interval='0 3 * * 0',  # 3 AM every Sunday
    start_date=datetime(2026, 1, 1),
    catchup=False,
    tags=['pennypilot', 'maintenance'],
) as cleanup_dag:
    start = EmptyOperator(task_id='start')
    cleanup = PythonOperator(task_id='cleanup_analytics', python_callable=cleanup_stale_analytics)
    end = EmptyOperator(task_id='end')
    start >> cleanup >> end
