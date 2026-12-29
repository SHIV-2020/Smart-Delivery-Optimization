# Windows 10/11: complete setup and run guide

This guide assumes a clean Windows machine. Use PowerShell or Windows Terminal. Install software from the official vendor sites and choose 64-bit installers.

## 1. Install prerequisites

1. **JDK 17**: install an LTS JDK (Temurin 17 or Oracle JDK 17). Set `JAVA_HOME` to the JDK folder, e.g. `C:\Program Files\Eclipse Adoptium\jdk-17...`. Add `%JAVA_HOME%\bin` to the System `Path`.
2. **Verify Java** in a new terminal: `java -version` and `javac -version`. Both should report 17.
3. **Apache Maven 3.9+**: download the binary zip, extract to `C:\Tools\apache-maven`, set `MAVEN_HOME=C:\Tools\apache-maven`, add `%MAVEN_HOME%\bin` to `Path`. Verify `mvn -version`; it should show Java 17.
4. **Node.js LTS (18 or 20)**: install the Windows x64 LTS MSI and keep the option to add Node to PATH. Verify `node -v` and `npm -v`.
5. **MySQL Server 8.0**: install using MySQL Installer. Choose Server and configure a strong root password. Keep port `3306`; remember the password. Install **MySQL Workbench 8.0** as the database GUI.
6. **Git for Windows**: install with default options. Verify `git --version`.
7. Optional: install **Visual Studio Code** for editing the project.

Close and reopen terminals after changing PATH.

## 2. Create the MySQL schema

1. Start the MySQL80 service (Windows Services) if it is not running.
2. Open MySQL Workbench and connect to your local instance using the root password.
3. Open `database/schema.sql` from this project (`File → Open SQL Script`).
4. Click the lightning bolt to execute the script. It creates the `logismart` database and the three required tables.
5. Follow `database/README_IMPORT.md` to import each CSV using Workbench's **Table Data Import Wizard**. The three files are in `data/`.
6. Verify row counts in a new SQL tab:
   ```sql
   USE logismart;
   SELECT COUNT(*) FROM delivery_orders;       -- expected 1800
   SELECT COUNT(*) FROM vehicle_master;        -- expected 52
   SELECT COUNT(*) FROM zone_distance_matrix;  -- expected 144
   ```
7. If import fails due to column mapping, reopen the wizard and map CSV headings to table columns by name. Confirm the first row is treated as column headers. Decimal columns should be numeric, not text.

## 3. Configure the Java backend

1. Open a terminal in the `backend` folder.
2. Open `src/main/resources/application.properties`. Default URL is `jdbc:mysql://localhost:3306/logismart...`; default username is `root`.
3. Set the database password without hardcoding it in the file. In PowerShell for the current terminal:
   ```powershell
   $env:DB_USERNAME="root"
   $env:DB_PASSWORD="YOUR_MYSQL_PASSWORD"
   $env:DB_URL="jdbc:mysql://localhost:3306/logismart?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
   ```
   Replace the password placeholder. Do not commit it to GitHub.
4. Build and start:
   ```powershell
   mvn clean package
   mvn spring-boot:run
   ```
5. The API should start on `http://localhost:8080`. Check `http://localhost:8080/api/health`. Expected JSON has status `UP`.
6. Test `http://localhost:8080/api/dashboard`. If it returns a database error, check MySQL service, schema, imported tables, credentials and port 3306.

## 4. Configure the React frontend

1. Open a second terminal in the `frontend` folder.
2. Install dependencies:
   ```powershell
   npm install
   ```
3. Start Vite:
   ```powershell
   npm run dev
   ```
4. Open the local URL printed by Vite, normally `http://localhost:5173`.
5. Dashboard cards should load order/fleet counts and historical KPIs. Click **Run optimization**. The result should show 1,800 allocated orders, 100% allocation, distance and cost comparisons, plus an assignment preview.
6. If the page says it cannot connect, ensure the backend is running on port 8080. If the browser reports a CORS error, confirm the frontend is running on port 5173 (the API allows this origin).

## 5. API smoke tests

Open PowerShell:
```powershell
Invoke-RestMethod http://localhost:8080/api/health
Invoke-RestMethod http://localhost:8080/api/dashboard
Invoke-RestMethod -Method Post http://localhost:8080/api/optimize
```
`GET /api/orders?limit=20` returns an order preview. The optimization response contains assignment rows and KPI totals.

## 6. Troubleshooting

- **`java` or `mvn` not recognized**: reopen terminal; check `JAVA_HOME`, `MAVEN_HOME` and PATH.
- **Unsupported class version**: Maven is using a different Java. Run `mvn -version` and point `JAVA_HOME` to JDK 17.
- **Access denied for user root**: set correct `DB_USERNAME`/`DB_PASSWORD`; test the same credentials in Workbench.
- **Unknown database/table**: execute `schema.sql` and import all three CSVs.
- **Port 3306/8080/5173 already in use**: stop the conflicting service or change the relevant port and matching API URL.
- **Empty dashboard**: check row counts and ensure import targeted schema `logismart`.
- **Import wizard encoding/number errors**: use UTF-8 CSV, comma delimiter and numeric decimal columns.

## 7. What to capture for submission

Capture genuine screenshots after your local run:
- Workbench schema and row counts for all three tables.
- Dashboard summary before optimization.
- Optimization result cards and assignment table.
- API health response.
- Test execution evidence.

Save them under `screenshots/` and update the evidence filenames in the workbook. Do not submit illustrative or fabricated screenshots.
