# InternshipSystem

Internship Admin System (Member B): a Java Swing admin app for managing student internship records and performance ratings, with data saved between sessions.

This repository holds the full CA2 NetBeans project. It starts from a main menu that opens either system:

- **Internship Admin System (Member B)**: create, search and delete student internship records, and add performance ratings.
- **Internship Enquiry System (Member A)**: browse student records and their rating periods.

## Features (Admin System)

- **Search** for students by Student ID or by name.
- **Create** student records with name, Student ID, course, company, internship role and allowance.
- **Validate** input:
  - The name may contain only letters and spaces.
  - The Student ID must be `P` followed by 7 digits (for example, `P1234567`).
  - The company must exist.
  - The allowance cannot be negative.
  - Each Student ID must be unique.
- **Add ratings** of weeks assessed and marks (0–100). Each rating is recorded with today's date.
- **Show results**: the average marks, and an overall score weighted by the weeks assessed, on a 0–4 grade-point scale:

  | Marks    | Grade points |
  |----------|--------------|
  | 80–100   | 4            |
  | 70–79    | 3            |
  | 60–69    | 2            |
  | 50–59    | 1            |
  | Below 50 | 0            |

- **Delete** the selected student record.
- **Save on exit**: choose to save and exit, exit without saving, or cancel.
- **Sound effects** for success, error, delete, startup and exit. The sounds are generated in code, so no audio files are needed.

## Project structure

```
src/
├── MainMenu.java              # Launcher for both systems
├── memberB/                   # Internship Admin System
│   ├── AdminFrame.java        # Swing GUI
│   ├── InternshipManagement.java  # Logic: create, search, rate, delete, save
│   ├── Student.java           # Student record and score calculation
│   ├── Company.java           # Company details
│   ├── FileHandler.java       # Loads and saves data
│   └── SoundManager.java      # Sound effects
└── memberA_CA2/               # Internship Enquiry System
internships.txt                # Starting data: companies and students
```

## Data files

- **`internships.txt`** holds the starting data: a count followed by the companies (`name;contact person;allowance`), then a count followed by the students (`course/class;student ID;name;company;role;number of ratings;weeks;marks;...`).
- **`internship_data.dat`** is created when you save on exit. It stores the data using Java serialization.

On startup, the app loads `internship_data.dat` if it exists, so your earlier changes are kept. If it doesn't exist, the app loads `internships.txt`. Both systems read the same data.

## Requirements

- JDK 25. The project is compiled with `javac.source=25`.
- Apache NetBeans, or Apache Ant.

## How to run

**In NetBeans:** open the project folder, then choose **Run Project** (F6). The main class is `MainMenu`.

**From the command line:**

```bash
ant jar
java -jar dist/CA2_AdminSystem.jar
```

Run the app from the project root so that it can find `internships.txt`.

## Author

Pyae Phyo Maung
