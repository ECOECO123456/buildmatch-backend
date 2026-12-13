# BuildMatch Backend

Spring Boot backend for BuildMatch. Flow: Android app (UI) -> Retrofit -> Spring Boot -> Firebase.

## Endpoints

| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/users/sync` | Verify Firebase ID token, return uid, email, role |
| POST | `/api/users/register` | Save client/worker profile to Firestore (verified=false) |
| POST | `/api/posts` | Create a post in Firestore (stamps userName, role, verified) |

All endpoints need header: `Authorization: Bearer <Firebase ID token>`

## Setup (Eclipse)

1. Install JDK 17 or newer and Eclipse IDE for Enterprise Java Developers.
2. Import: File > Import > Maven > Existing Maven Projects > select this folder.
3. Wait for Maven to download dependencies.
4. Get service account key (FREE, no billing):
   - Firebase Console > Project buildmatch-22e40 > Project settings > Service accounts
   - Click "Generate new private key" > download the JSON file.
   - Rename it to `serviceAccountKey.json` and put it in `src/main/resources/`.
   - NEVER commit this file to GitHub (it is in `.gitignore`).
5. Run: right-click `BuildmatchBackendApplication.java` > Run As > Java Application.
6. Test: open `http://localhost:8080/` in a browser. A 404 page means the server is running.

## Deploy (Render, free tier)

1. Push this project to GitHub.
2. Render dashboard > New > Web Service > connect the repo.
3. Build command: `mvn clean install -DskipTests`
4. Start command: `java -jar target/buildmatch-backend-0.0.1-SNAPSHOT.jar`
5. Environment variable: `FIREBASE_SERVICE_ACCOUNT_JSON` = the whole content of the service account JSON file (paste it as one line).
6. Deploy. The URL will be `https://<your-service>.onrender.com`.

## Notes

- The backend uses the Firebase Admin SDK, so it can read/write Firestore and verify ID tokens.
- New registrations are saved with `verified=false` (admin verifies them in the dashboard).
- Free tier sleeps after ~15 min idle; first request after sleep takes 30s-1min to wake.