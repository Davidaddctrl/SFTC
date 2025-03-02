from fastapi import FastAPI
from pydantic import BaseModel

app = FastAPI()

true = True
false = False

fake_transactions = {
    "entries": [
        {
            "money": 45.0,
            "description": "Grocery Store",
            "type": "SPENT",
            "date": "2024-11-03",
            "card_name": "Bank"
        },
        {
            "money": 3.5,
            "description": "Coffee Shop",
            "type": "SPENT",
            "date": "2024-11-07",
            "card_name": "Bank"
        },
        {
            "money": 15.0,
            "description": "Train Ticket",
            "type": "SPENT",
            "date": "2024-11-12",
            "card_name": "Bank"
        },
        {
            "money": 22.0,
            "description": "Takeaway",
            "type": "SPENT",
            "date": "2024-11-18",
            "card_name": "Bank"
        },
        {
            "money": 75.0,
            "description": "Clothes Shopping",
            "type": "SPENT",
            "date": "2024-11-24",
            "card_name": "Bank"
        },
        {
            "money": 50.0,
            "description": "Petrol Station",
            "type": "SPENT",
            "date": "2024-11-30",
            "card_name": "Bank"
        }
    ],
    "cards": [{ "name": "Bank" }],
    "categories": [
        { "name": "Shopping", "color": 4 },
        { "name": "Debt Payment", "color": 0 },
        { "name": "Monthly", "color": 14 },
        { "name": "Occasional", "color": 1 },
        { "name": "Salary", "color": 6 },
        { "name": "Transport", "color": 3 },
        { "name": "Food & Drink", "color": 5 },
        { "name": "Entertainment", "color": 7 },
        { "name": "Bills & Utilities", "color": 2 }
    ],
    "recurringTransactions": [
        {
            "money": 2200.0,
            "description": "Salary Deposit",
            "type": "EARNED",
            "date": "2024-11-01",
            "recurring_type": "MOND",
            "end_date_enabled": false,
            "card_name": "Bank"
        },
        {
            "money": 250.0,
            "description": "Freelance Payment",
            "type": "EARNED",
            "date": "2024-10-25",
            "recurring_type": "MOND",
            "end_date_enabled": false,
            "card_name": "Bank"
        },
        {
            "money": 60.0,
            "description": "Gym Membership",
            "type": "SPENT",
            "date": "2024-11-05",
            "recurring_type": "MOND",
            "end_date_enabled": false,
            "card_name": "Bank"
        },
        {
            "money": 100.0,
            "description": "Utility Bill",
            "type": "SPENT",
            "date": "2024-11-15",
            "recurring_type": "MOND",
            "end_date_enabled": false,
            "card_name": "Bank"
        },
        {
            "money": 30.0,
            "description": "Streaming Subscription",
            "type": "SPENT",
            "date": "2024-11-20",
            "recurring_type": "MOND",
            "end_date_enabled": false,
            "card_name": "Bank"
        }
    ],
    "recurringOverrides": []
}


@app.get("/1234/get")
def get_fake_transactions():
    return fake_transactions

