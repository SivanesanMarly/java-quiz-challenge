# ☕ Java Quiz Challenge

A simple 10-question Java trivia quiz built with **Java Swing**, with **Next** /
**Bookmark** navigation, per-question review via bookmarks, and score
persistence to a local **SQLite** database.

This version keeps the original app's logic 100% intact and re-skins it with
a cleaner, modern UI — gradient header, rounded "card" question panel,
progress bar, and styled buttons.

## Preview

> The images below are design mockups of the app's layout and color scheme
> (generated to illustrate the UI, since Swing apps can't be rendered as a
> static image without a display). Replace them with real screenshots taken
> on your machine — see [Adding real screenshots](#adding-real-screenshots).

**Question screen**

![Question screen](docs/images/ui_preview.png)

**Bookmarks panel** — flagged questions can be revisited from the sidebar

![Bookmarks panel](docs/images/bookmarks_panel.png)

**Result dialog** — final score shown after the last question

![Result dialog](docs/images/result_dialog.png)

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
│       ├── ui_preview.png
│       ├── bookmarks_panel.png
│       └── result_dialog.png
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

## Adding real screenshots

Once you've run the app locally:

1. Take screenshots of the running window — the question screen, the
   bookmarks panel with a couple of bookmarks added, and the result dialog
   after finishing the quiz.
2. Save them over the existing files in `docs/images/` using the same names
   (`ui_preview.png`, `bookmarks_panel.png`, `result_dialog.png`), so the
   links in this README keep working automatically.

## How scoring works

Each question is checked against a fixed answer key when you move past it
(via **Next** or a bookmark jump). The running total is saved to
`swetha.db` when you finish the last question, and shown in a popup.

## License

Add a license of your choice (e.g. MIT) if you plan to share this publicly.