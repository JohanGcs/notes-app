# Notes App

A Java Swing desktop application to register students and compute their final grade (35% first midterm, 35% second midterm, 30% final), show the group average, and persist records to a text file. The source code and identifiers are in Spanish.

## Stack

- Java
- Swing (desktop GUI)

## Structure

- `src/GUI`: graphical interface.
- `src/Kernel`: business rules and validation.
- `src/Persistencia`: text-file read and write.

## Run

Launch `Kernel.MainApp`.

## Learning outcomes

This project demonstrates separation of UI, grade validation and text-file persistence.

## Command-line quick start

From the repository root with a Java JDK installed:

**Windows (PowerShell)**

```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse -Filter *.java -Path src).FullName
java -cp "out;src" Kernel.MainApp
```

**Linux / macOS**

```bash
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp "out:src" Kernel.MainApp
```

Run in a graphical desktop environment. Try valid and invalid grades, register students, and inspect the calculated group average.
