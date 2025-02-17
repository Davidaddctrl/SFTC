from fastapi import FastAPI
import json

app = FastAPI()


@app.get("/1234/get")
async def root():
    return json.load(open("1234.json"))