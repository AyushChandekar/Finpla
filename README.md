# FinPla 


Steps and requirements to Run on local device:
FinPla is a personal finance management application that helps users track their expenses, categorize transactions, and receive financial advice using AI.

Modules:
- android: Android app (Java, MVVM)
- backend: Spring Boot service (PostgreSQL, REST)
- ai-service: FastAPI microservice (categorize, predict, advisor)

Firebase Setup:
- create new project in firebase console
- Package name com.finpla
- Download google-services.json and place in android/app/


Quick start
- AI service
  - cd ai-service
  - python -m venv .venv && .venv\Scripts\activate
  - pip install -r requirements.txt
  - set GROQ_API_KEY=your_key
  - uvicorn app.main:app --host 0.0.0.0 --port 8000 --reload
- Backend
  - cd backend
  - set DB_URL=jdbc:postgresql://localhost:5432/finpla
  - set DB_USER=postgres
  - set DB_PASS=your_db_password
  - set AI_BASE_URL=http://localhost:8000/ai/v1
  - mvn spring-boot:run
- Android
  - Open android/ in Android Studio
  - Add google-services.json to android/app/
  - Set backend base URL to http://10.0.2.2:8080 for emulator


Authorship & Rights
This report and the Finpla project were created and authored by Ayush Chandekar. All
content, design, and implementation are original works. Unauthorized reproduction or
distribution of this material is prohibited without explicit permission from the author.
Prepared by: Ayush Chandekar
Role: Full Stack Developer
Contact: ayushcreations2005@gmail.com