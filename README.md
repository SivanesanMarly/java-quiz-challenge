# ☕ Java Quiz Challenge

A simple 10-question Java trivia quiz built with **Java Swing**, with **Next** /
**Bookmark** navigation, per-question review via bookmarks, and score
persistence to a local **SQLite** database.

This version keeps the original app's logic 100% intact and re-skins it with
a cleaner, modern UI — gradient header, rounded "card" question panel,
progress bar, and styled buttons.

## Preview

> The image below is a design mockup of the app's layout and color scheme
> (generated to illustrate the UI, since Swing apps can't be rendered as a
> static image without a display). Replace it with a real screenshot taken
> on your machine — see [Adding a real screenshot](#adding-a-real-screenshot).

![Java Quiz Challenge UI preview](docs/images/ui_preview.png)

## Features

- 10 multiple-choice Java/programming questions
- **Next** button to advance through questions
- **Bookmark** button to flag a question and jump back to it later from the
  bookmarks panel
- Live progress bar and "Question X of 10" indicator
- Final score is written to a local `swetha.db` SQLite database (table
  `siva`) and shown in a result dialog

## Requirements

- JDK 8 or later
- [sqlite-jdbc](https://github.com/xerial/sqlite-jdbc) driver jar on the
  classpath (used for saving the score)

## Project structure

```
mysqlce/
├── testpa.java          # main application (UI + quiz logic)
├── docs/
│   └── images/
│       └── ui_preview.png
├── README.md
└── .gitignore
```

## Build & run

From the folder that contains the `mysqlce` package directory:

```bash
# compile
javac -cp .:sqlite-jdbc-<version>.jar mysqlce/testpa.java

# run
java -cp .:sqlite-jdbc-<version>.jar mysqlce.testpa
```

> On Windows, replace `:` with `;` in the classpath.

## Adding a real screenshot

Once you've run the app locally:

1. Take a screenshot of the running window.
2. Save it as `docs/images/ui_preview.png` (overwriting the mockup), or add
   additional images (e.g. `docs/images/bookmarks.png`,
   `docs/images/result.png`) and reference them here:

   ```markdown
   ![Question screen](docs/images/ui_preview.png)
   ![Bookmarks panel](docs/images/bookmarks.png)
   ![Result dialog](docs/images/result.png)
   ```

## How scoring works

Each question is checked against a fixed answer key when you move past it
(via **Next** or a bookmark jump). The running total is saved to
`swetha.db` when you finish the last question, and shown in a popup.

## License

Add a license of your choice (e.g. MIT) if you plan to share this publicly.