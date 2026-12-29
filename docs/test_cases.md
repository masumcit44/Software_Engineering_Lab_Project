# Test cases — AgroLeaf AI (manual, on a real phone)

**Owner:** Md. Nazim Uddin · Fill **Actual** and **Pass/Fail** during testing (Day 5 and Day 6).

| ID | Feature | Steps | Expected result | Actual | Pass/Fail |
|---|---|---|---|---|---|
| TC01 | F1 Take photo | Home → 📷 ছবি তুলুন → take a rice-leaf photo | Result screen opens with that photo | | |
| TC02 | F1 Take photo | Home → 📷 → press Back in the camera | Back on Home, no crash | | |
| TC03 | F2 Upload photo | Home → 🖼 → choose a leaf photo from the gallery | Result screen opens with that photo | | |
| TC04 | F2 Upload photo | Home → 🖼 → press Back without choosing | Back on Home, no crash | | |
| TC05 | F3 Detect | Upload `blast.jpg` | "ছবি পরীক্ষা করা হচ্ছে…" then a result within a few seconds | | |
| TC06 | F4 Name | Upload `blast.jpg` | "ব্লাস্ট রোগ (Rice Blast)" | | |
| TC07 | F5 Confidence | Upload `blast.jpg` | "নিশ্চয়তা: 97%" or "98%" | | |
| TC08 | F6 Not Sure | Upload `leaf_smut.jpg` | Orange "আমি নিশ্চিত নই। আরও পরিষ্কার ছবি দিন।"; no disease shown | | |
| TC09 | F6 Not Sure | Take a very blurry photo | "আমি নিশ্চিত নই…" | | |
| TC10 | Not rice | Take a photo of a wall, sky or a hand | "আমি নিশ্চিত নই" or "এটি ধানপাতা নয়"; no disease shown | | |
| TC11 | F7 Symptoms | Upload `tungro.jpg` | লক্ষণ section with bullet points in Bangla | | |
| TC12 | F8 Prevention | Upload `tungro.jpg` | করণীয় section with bullet points; **no chemical names or doses** | | |
| TC13 | F9 Bangla | Look at every screen | All text readable Bangla; nothing cut off | | |
| TC14 | F12 List | Home → 📖 রোগের তথ্য | 6 cards (healthy + 5 diseases), Bangla + English names | | |
| TC15 | F12 Detail | Tap "ব্লাস্ট রোগ" card | Name, summary, symptoms, prevention, expert note | | |
| TC16 | About | Home → ℹ️ অ্যাপ সম্পর্কে | Title, 3 paragraphs, orange warning | | |
| TC17 | Offline | Airplane mode ON → upload `blast.jpg` | Same result as TC06 (works without internet) | | |
| TC18 | Scan again | On a result → 🔄 আবার স্ক্যান করুন | Back on Home | | |
| TC19 | F10 Save | Upload `blast.jpg`, then Home → আগের স্ক্যান | The new scan is at the top of the list | | |
| TC20 | F11 History | Tap a saved scan | Its photo, disease name, confidence and date | | |
| TC21 | F11 History | Delete one scan, then delete all | The app asks first; the list becomes empty | | |

> F10 Save results and F11 Scan history are in the app now (SQLite), see TC19 to TC21.
> Test photos: `model_tools/test_images/` in the repo (copy them to the phone).
