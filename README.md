# Formula 1 Championship Management System

A Java console and Swing desktop application for managing a Formula 1 championship.

## Features

- Register and remove drivers and manage driver replacements within teams.
- Calculate championship points and sort standings.
- Enter completed races and preserve historical finishing positions.
- Generate random and starting-position-weighted races.
- Search driver race history and display races by date.
- Save and reload championship data locally.

## Run

Requires a Java Development Kit (JDK). Tested with Java 21.

From the project directory:

```bash
javac -d build *.java
java -cp build main
```

Select option 8 to open the Swing interface. Close the window to return to the console.
Use option 7 to save changes before exiting. Save files contain Java-serialized objects,
not plain text, despite their `.txt` extension. Only load trusted local save files.

## Behaviour

The console accepts full names, teams and locations. One active driver per team is
enforced, following the existing single-driver-per-team coursework model. Replacing
a driver starts new statistics and preserves historical race records. Points are
awarded for the first ten finishing positions. Finishes outside the top ten count
toward races entered but do not earn points. For a probability race, the existing
weighted starting-position approach is restricted to the available starting positions
(up to nine), with the remaining finishers shuffled.

## Maintenance

This update fixes console input handling, validation, race scoring, historical records,
save/load handling, and Swing table and race-generation edge cases. Existing source
references in the Java files are retained.
