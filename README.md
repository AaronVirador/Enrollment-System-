# Enrollment System: Beginner Guide

A Java web app that runs on your own computer (localhost). You open it in a browser at http://localhost:8080.

## Folder map

| Folder or file | What is inside | Edit it when you want to... |
|---|---|---|
| `assets/` | Images and styles | Replace the logo or background, or change colors |
| `assets/login.css` | Login page styles | Change the login colors (the `:root` box at the top) |
| `assets/app.css` | Dashboard styles | Change the header or button colors |
| `sql/` | Database setup scripts | Change the table design (rarely) |
| `src/app/Main.java` | Starts the server and lists every page address | Add a new page |
| `src/config/AppConfig.java` | Database address, username, password, port | Change the database password |
| `src/db/Database.java` | Opens the database connection | Rarely |
| `src/model/` | `Role.java` (the 4 roles) and `User.java` | Add or rename a role |
| `src/util/` | Password hashing and text cleaning helpers | Rarely |
| `src/dao/` | Database queries (`UserDao.java`) | Add a new database query |
| `src/ui/` | What each screen looks like | Change text and layout of a screen |
| `setup.ps1` / `setup.sh` | Start scripts: check Java, compile, start the server | Rarely |
| `src/web/` | Login checks, access rules, page routing. `LoginLimiter.java` holds the 3-try, 30-second sign-in pause | Change who can open which page, or the sign-in pause |
| `src/model/EastianHelp.java` | Eastian's explanations and examples for each question | Change what Eastian says about a question |

## The pages (in `src/ui/`)

| File | Screen |
|---|---|
| `LoginPage.java` | Welcome screen with the 4 role buttons, and the sign-in form |
| `EnrolleePage.java` | Enrollee page (no login needed) |
| `AdminPage.java` | Admin dashboard |
| `AdviserPage.java` | Adviser dashboard |
| `RegistrarPage.java` | Registrar dashboard |
| `Layout.java` | The shared frame around every page (header, panels) |

## Easy changes

**Change the text on a page:** open its file in `src/ui/` and edit the text inside the `String body = """ ... """;` block. Keep the tags such as `<h1>` and `<p>`.

**Change the colors on the login page:** open `assets/login.css` and edit the `:root` box at the top:
```css
:root {
  --green: #1f8a46;          /* buttons and accents */
  --navy-rgb: 1, 23, 61;     /* the tint over the photo */
  --overlay-opacity: .65;    /* 0 = no tint, 1 = solid */
}
```

**Change the database password:** update both `sql/setup_user.sql` and `src/config/AppConfig.java`. They must match.

**Add a picture:** put the file in `assets/`. In HTML, use it as `<img src="/assets/yourfile.png">`.

## What to download

| What | Needed for | Where to get it |
|---|---|---|
| JDK 21 or newer (Java) | Running the system | Windows: https://adoptium.net (choose Temurin, JDK 21 or newer, MSI installer). Linux: `sudo apt install openjdk-21-jdk` |
| This project | Everything | The GitHub repository, or the zip file |
| Git (optional) | Downloading and updating from GitHub | Windows: https://git-scm.com. Linux: `sudo apt install git` |
| MySQL 8 + Connector/J (optional, later) | The database, when the school turns it on | See "Setting up the MySQL database (later)" below |

Check Java after installing: `javac -version` should print `javac 21` or higher. On Windows, close and reopen PowerShell first.

## Quick start on Windows (PowerShell)

1. Open the project folder in File Explorer, click the address bar, type `powershell`, and press Enter.
2. Run:
   ```powershell
   powershell -ExecutionPolicy Bypass -File .\setup.ps1
   ```
   The script checks Java, compiles the project, and starts the server.
3. Open http://localhost:8080 in your browser.
4. To stop, click the PowerShell window and press **Ctrl + C**.

If Windows Firewall asks about Java, allow it on private networks.

## Quick start on Linux (and macOS)

```bash
cd enrollment-system
chmod +x setup.sh     # only needed once
./setup.sh
```

Then open http://localhost:8080. To stop, press **Ctrl + C**.

## Updating the project

- **From GitHub:** `git pull` in the project folder, then run the setup script again.
- **From a new zip:** unzip it over the old folder (keep the `lib` folder with any jar you added), then run the setup script again.

## Doing it by hand (if the script does not work)

Windows (PowerShell):
```powershell
javac -encoding UTF-8 -d out -cp "lib/*" (Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName })
java -cp "out;lib/*" app.Main
```

Linux or macOS:
```bash
javac -encoding UTF-8 -d out -cp "lib/*" $(find src -name "*.java")
java -cp "out:lib/*" app.Main
```

**Always run these from the project folder.** The app finds the `assets` folder relative to where you start it.

## Setting up the MySQL database (later)

The app is set up to use MySQL, but the enrollment and section data is not stored there yet. Do these steps only when the school is ready:

1. **Install MySQL 8** and start the server.
2. **Download MySQL Connector/J** from https://dev.mysql.com/downloads/connector/j/ (choose "Platform Independent", ZIP). Copy the file named `mysql-connector-j-*.jar` into the `lib` folder.
3. **Create the user and the tables.** Run these from the `sql` folder, and enter the MySQL root password when asked:
   - Windows (PowerShell): `Get-Content setup_user.sql | mysql -u root -p` then `Get-Content schema.sql | mysql -u root -p`
   - Linux or macOS: `mysql -u root -p < setup_user.sql` then `mysql -u root -p < schema.sql`
4. **Leave `USE_DATABASE = false`** in `src/config/AppConfig.java` until the database work is finished. Setting it to `true` now is not yet supported for all the data.

The database password is in `src/config/AppConfig.java` and `sql/setup_user.sql`. Keep those two files private when the project is shared.

## Test accounts

| Username | Password | Role |
|---|---|---|
| admin | admin123 | Admin |
| adviser1 | adviser123 | Adviser |
| registrar | registrar123 | Registrar |
| enrollee1 | enrollee123 | Enrollee (not needed, enrollees go straight in) |
