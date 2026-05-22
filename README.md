# AiScanner Backend Server

This is a Flask-based backend for the AiScanner Android application. It handles user authentication and scan data storage using SQLite.

## Features
- User registration and login with JWT authentication.
- Secure password hashing.
- Scan storage (label, location, image, and user association).
- Retrieve and delete scans.

## Setup Instructions

### 1. Prerequisites
- Python 3.x installed.
- Pip (Python package manager).

### 2. Install Dependencies
Navigate to the project root and run:
```bash
pip install -r requirements.txt
```

### 3. Run the Server
Execute the following command:
```bash
python server.py
```
The server will start on `http://0.0.0.0:5000`.

## API Endpoints

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| POST | `/api/register` | Create a new user account | No |
| POST | `/api/login` | Login and receive a JWT token | No |
| POST | `/api/scans` | Save a new scan | Yes |
| GET | `/api/scans/<userId>` | Get all scans for a specific user | Yes |
| DELETE | `/api/scans/<scanId>` | Delete a specific scan | Yes |

## Connection from Android
- If using an **Android Emulator**, the base URL is `http://10.0.2.2:5000`.
- If using a **Physical Device**, use your PC's local IP address (e.g., `http://192.168.1.x:5000`) and ensure both are on the same Wi-Fi.
