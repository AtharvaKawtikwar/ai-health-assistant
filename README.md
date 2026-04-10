# AI Health Assistant

AI Health Assistant is a full-stack MVP for tracking food, sleep, and gym workouts, then generating daily rules-based recommendations. The backend is built with Django REST Framework and PostgreSQL. The mobile client is an Android app written in Java and XML with Retrofit and MPAndroidChart.

## Repo layout

```text
ai-health-assistant/
├── backend/              Django project and apps
├── android-app/          Android Studio project
├── requirements.txt      Backend Python dependencies
├── .env.example          Backend environment variable template
└── README.md
```

## Backend features

- JWT auth with `djangorestframework-simplejwt`
- User profile setup
- Food logging
- Sleep logging
- Workout sessions and exercise logs
- Daily dashboard summary
- Weekly dashboard summary
- Rules-based daily recommendations
- Recommendation feedback capture for pilot users
- Weekly check-in capture for energy, soreness, hunger, stress, and adherence
- Django admin support
- Sample data seed command

## Android features

- Splash, login, and signup flow
- JWT token storage with `SharedPreferences`
- Profile setup screen
- Dashboard with recommendations
- Weekly progress view with chart
- Food, sleep, and workout logging flows
- Retrofit integration against the backend API

## Backend setup

### 1. Create PostgreSQL database

Create a PostgreSQL database named `ai_health_assistant` or use your own name and put it in `.env`.

Example with `psql`:

```sql
CREATE DATABASE ai_health_assistant;
```

### 2. Create and activate a virtual environment

Windows PowerShell:

```powershell
python -m venv .venv
.\.venv\Scripts\Activate.ps1
```

macOS/Linux:

```bash
python3 -m venv .venv
source .venv/bin/activate
```

### 3. Install backend dependencies

From the repo root:

```bash
pip install -r requirements.txt
```

### 4. Configure environment variables

Copy `.env.example` to `.env` in the repo root and update the values.

Required variables:

- `SECRET_KEY`
- `DEBUG`
- `ALLOWED_HOSTS`
- `CORS_ALLOWED_ORIGINS`
- `DB_NAME`
- `DB_USER`
- `DB_PASSWORD`
- `DB_HOST`
- `DB_PORT`
- `OPENAI_API_KEY` to enable AI recommendations
- `OPENAI_MODEL` to choose the OpenAI model
- `AI_RECOMMENDATIONS_ENABLED` to turn the AI layer on or off
- `AI_RECOMMENDATION_MAX_INSIGHTS` to cap the number of AI insights

Example `.env`:

```env
SECRET_KEY=django-insecure-change-me
DEBUG=True
ALLOWED_HOSTS=127.0.0.1,localhost
CORS_ALLOWED_ORIGINS=http://10.0.2.2:8000,http://127.0.0.1:8000,http://localhost:8000
DB_NAME=ai_health_assistant
DB_USER=postgres
DB_PASSWORD=postgres
DB_HOST=localhost
DB_PORT=5432
```

### 5. Run migrations

From `backend/`:

```bash
python manage.py migrate
```

### 6. Optional: seed demo data

From `backend/`:

```bash
python manage.py seed_sample_data
```

Demo credentials created by the seed command:

- Username: `demo_user`
- Password: `DemoPass123!`

### 7. Start the backend server

From `backend/`:

```bash
python manage.py runserver
```

Backend base URL:

- Local machine: `http://127.0.0.1:8000/`
- Android emulator: `http://10.0.2.2:8000/`

## Android setup

### Prerequisites

- Android Studio
- Android SDK installed
- JDK 17

### 1. Configure local Android SDK path

Copy `android-app/local.properties.example` to `android-app/local.properties` and set your real SDK path.

Example:

```properties
sdk.dir=C\:\\Users\\YOUR_USERNAME\\AppData\\Local\\Android\\Sdk
```

### 2. Configure backend base URL

The Android app reads `BASE_URL` from Gradle and defaults to:

```text
http://10.0.2.2:8000/
```

If you want to override it from the command line:

```bash
gradle assembleDebug -PBASE_URL=http://10.0.2.2:8000/
```

### 3. Generate or restore the Gradle wrapper JAR

This repo includes `gradle-wrapper.properties`, but `android-app/gradle/wrapper/gradle-wrapper.jar` is not present yet. Before running `gradlew`, generate the wrapper once on a machine with Gradle installed:

```bash
cd android-app
gradle wrapper
```

If you use Android Studio, you can also open the project and let it sync using a local Gradle installation first, then keep the generated wrapper files.

### 4. Build and run the Android app

From `android-app/` after the wrapper JAR exists:

Windows:

```powershell
.\gradlew.bat assembleDebug -PBASE_URL=http://10.0.2.2:8000/
```

macOS/Linux:

```bash
./gradlew assembleDebug -PBASE_URL=http://10.0.2.2:8000/
```

Or open `android-app/` in Android Studio and run the `app` configuration on an emulator.

## API summary

### Auth

- `POST /api/auth/register/`
- `POST /api/auth/login/`
- `POST /api/auth/refresh/`
- `GET /api/auth/me/`

### Profile

- `GET /api/profile/`
- `POST /api/profile/`
- `PUT /api/profile/`

### Food

- `POST /api/food/`
- `GET /api/food/?date=YYYY-MM-DD`
- `PUT /api/food/<id>/`
- `DELETE /api/food/<id>/`

### Sleep

- `POST /api/sleep/`
- `GET /api/sleep/?date=YYYY-MM-DD`
- `PUT /api/sleep/<id>/`
- `DELETE /api/sleep/<id>/`

### Workouts

- `POST /api/workouts/`
- `GET /api/workouts/?date=YYYY-MM-DD`
- `GET /api/workouts/<id>/`
- `PUT /api/workouts/<id>/`
- `DELETE /api/workouts/<id>/`

### Exercises

- `POST /api/exercises/`
- `PUT /api/exercises/<id>/`
- `DELETE /api/exercises/<id>/`

### Dashboard

- `GET /api/dashboard/today/`
- `GET /api/dashboard/weekly/`

### Recommendations

- `GET /api/recommendations/today/`
- `POST /api/recommendations/generate/`
- `POST /api/recommendations/feedback/`
- `GET /api/recommendations/checkins/`
- `POST /api/recommendations/checkins/`

## Pilot flow

This app is now ready for a small first-user pilot.

Use this flow for each pilot user:

1. Register and complete the profile setup.
2. Log food, sleep, and workouts throughout the week.
3. Open the dashboard daily and mark recommendations as helpful or not helpful.
4. Submit one weekly check-in at the end of the week.
5. Review the weekly dashboard and recommendation feedback in Django admin or by calling the API.

The recommendation engine uses:

- the user’s current logs
- the last check-in
- recent recommendation feedback
- optional AI personalization when `OPENAI_API_KEY` is set

When AI is enabled, the app uses the OpenAI Responses API to generate a small number of personalized coaching insights on top of the rules engine. If the API key is missing or the AI call fails, the app falls back to the rules engine so the product still works.

That means the suggestions will get more personal as more data is collected across the pilot week.

## Verification completed

- `python manage.py check` passes
- `python -m compileall backend` passes
- Android XML files parse successfully

## Known setup limitations

- The Android Gradle wrapper JAR is not checked in yet, so `gradlew` cannot run until you generate it with a local Gradle installation.
- Android compilation was not executed in this environment because Gradle was unavailable here.
- Backend migration execution was not run here against a live PostgreSQL instance, so you still need a running database before `python manage.py migrate`.

## Future improvements

- Add a checked-in Postman collection
- Add refresh-token retry flow on Android
- Add editing support in Android for existing food, sleep, and workout entries
- Add unit and integration tests for backend and Android layers
- Add CI for Django checks and Android builds
