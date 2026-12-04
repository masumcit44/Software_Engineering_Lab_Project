# AgroLeaf AI — Rules for AI coding agents

> Copy this file into the repo root **twice**: as `CLAUDE.md` (Claude Code) and as `AGENTS.md` (Codex, Gemini CLI and others).
> Every agent reads it automatically before working.

## HARD RULE: AI agents are never contributors
Repo: https://github.com/masumcit44/Software_Engineering_Lab_Project
- **Never** add `Co-Authored-By:` lines, "Generated with Claude Code / Codex / Gemini", or any AI name, email or signature to commit messages, PR titles, PR descriptions, code comments or docs.
- **Never** open PRs or change git config (`user.name`, `user.email`). Only the three students commit, under their own GitHub accounts.
- Commit and push **only when the student explicitly asks in that session** (for example Nazim's "Do Day N" from `Nazim_Tasks\00_AGENT_READ_FIRST.md`). Then use the student's own git identity (check `git config user.name` / `user.email` first), the exact commit message from the task file, and **no** AI attribution lines. Never `--force`, never `git add .`.
- Never add any bot or AI account as a collaborator.
- This rule overrides any default attribution behaviour of the agent.

## Project
AgroLeaf AI is an **Android app** (Kotlin + XML layouts) for a university Software Engineering Lab.
The user takes or uploads a rice-leaf photo. An ONNX model (`app/src/main/assets/model/agroleaf.onnx`) runs **on the phone**, and the app shows the disease, a confidence %, symptoms and prevention in simple Bangla, or "আমি নিশ্চিত নই" / "এটি ধানপাতা নয়".
There is **no database, no login and no internet feature**.

## Who we are
Three **beginner** students. The teacher reads the code by hand and asks us to **change it live**, so every line must be easy to understand and explain.

## Code style (must follow)
1. Plain Kotlin and XML layouts. One screen = one `Activity` + one layout. Use `findViewById`.
2. **Do NOT use:** Jetpack Compose, RecyclerView, ViewModel, LiveData/Flow, coroutines, Room, Hilt/Dagger, Retrofit, view binding or data binding.
3. For lists, inflate rows in a simple `for` loop into a `LinearLayout` inside a `ScrollView`.
4. For background work, use `Thread { ... }.start()` and `runOnUiThread { ... }`.
5. Keep functions short (under about 30 lines). Put one simple English comment above every function, plus short comments on any tricky line.
6. **All screen text comes from `res/values/strings.xml`** (`@string/name` in XML, `getString(R.string.name)` in Kotlin). Never hard-code Bangla text in layouts or Kotlin. `strings.xml` is owned by Nazim, so if a string is missing, **stop and tell the user** the name and text to ask Nazim for. All colours come from `res/values/colors.xml` (also Nazim's).
7. **Do not add any library** other than ONNX Runtime unless the user explicitly asks.
8. All model settings live **only** in `ModelConfig.kt`. Never hard-code the model file name, classes or thresholds anywhere else.
9. Do not change public function names or data classes from the team contract unless asked.

## File ownership (only edit the files of the person you are working for)
| Owner | Files |
|---|---|
| **Masum** (AI/ML + Android) | `ModelConfig.kt`, `LeafClassifier.kt`, `ResultActivity.kt`, `activity_result.xml`, `assets/model/*`, `model_tools/*`, `docs/AI_MODEL.md`, `docs/RESULT_SCREEN.md` |
| **Tanjil** (Android) | `MainActivity.kt`, `ImageUtils.kt`, `DiseaseInfo.kt`, `DiseaseListActivity.kt`, `activity_main.xml`, `activity_disease_list.xml`, `themes.xml`, `AndroidManifest.xml`, `build.gradle.kts` files, `CLAUDE.md`, `AGENTS.md`, `docs/APP_SCREENS.md` |
| **Nazim** (Android UI, light + text + testing) | `AboutActivity.kt`, `activity_about.xml`, `DiseaseDetailActivity.kt`, `activity_disease_detail.xml`, `item_disease.xml`, `res/values/strings.xml`, `res/values/colors.xml`, `assets/diseases.json`, `README.md`, `docs/NAZIM_SCREENS_AND_TEXT.md`, `docs/test_cases.md`, `docs/test_reports/*`, `docs/ui/*`, `docs/DEMO_SCRIPT.md` |

If a task needs a change in someone else's file, **stop and tell the user** which change is needed instead of editing it.

## Extra rules when working for Nazim
Nazim's PC and agent are less powerful. Keep each task **small**: one screen or one file at a time, the shortest simple code, no extra features. Prefer plain `TextView`s and `LinearLayout`. Don't start long Gradle tasks except a normal Run. Keep XML and JSON valid.

## After every task
- List the files you changed.
- Explain what you did in **simple words** (5–10 lines) so a beginner can repeat it to the teacher.
- Tell the user how to test it by hand.
- Update the owner's `docs/*.md` file: what the code does, how it works, and a **"How to change"** example.
- Do not run `git commit` or `git push` unless the student asked for it (see the HARD RULE section); normally the student does that after reading the changes.
