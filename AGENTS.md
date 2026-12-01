# Project deltas

Local Android practical exam **Mã số: 44858** (`StudentExam44858`), Kotlin + XML native Views + SQLite + RecyclerView.

- Keep edits strictly inside `StudentExam44858`; never modify sibling projects in `AndroidStudioProjects` unless requested.
- Native `AppCompatActivity`, `EditText`, `SQLiteOpenHelper`, `RecyclerView`, and explicit `Intent`; no Jetpack Compose, Room, or external dependencies.
- Window 01 (`MainActivity`) validates non-blank dish name, description, and numeric price before sending to Window 02 (`DishListActivity`) (Câu 2a).
- Window 02 (`DishListActivity`) `Back` button returns to Window 01 via `Intent.FLAG_ACTIVITY_REORDER_TO_FRONT` without destroying Window 02 (`finish()` is NOT called) (Câu 2b).
- Window 02 stores incoming dish data in local SQLite (`DishDatabase`) once per unique submission ID and renders the list via `RecyclerView` matching Figure 02 (`item_dish.xml`) (Câu 3a, 3b, 3c).
- Use isolated `verification` buildType (`com.example.studentexam44858.verification`) for automated tests.
- Follow `DESIGN.md` with paired light/dark tokens, readable >= 4.5:1 contrast, zero horizontal overflow, and zero text overlap across mobile and desktop viewports.
- Verify `make build`, `make test`, `make lint`, and `node scripts/check-docs.js`, plus two UI stress rounds.
