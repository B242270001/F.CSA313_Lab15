# Лаб 15 — Git workflow, PR review, CI

F.CSA313 Программ хангамжийн чанарын баталгаа ба тест (2026 намар)

| | |
|---|---|
| Оюутан | А.Төгөлдөр |
| Оюутны код | B242270001 |
| GitHub | [B242270001](https://github.com/B242270001) |
| Гүйцэтгэсэн хэлбэр | Ганцаараа (Хэсэг 3-ын нөөц хувилбар: self-review + AI review) |

### Орчин (`results/versions.txt`)

```text
openjdk version "25.0.5.1" 2026-11-17
OpenJDK Runtime Environment (build 25.0.5.1+2-1-26.04.1-Ubuntu)
OpenJDK 64-Bit Server VM (build 25.0.5.1+2-1-26.04.1-Ubuntu, mixed mode, sharing)
Apache Maven 3.9.12
Maven home: /usr/share/maven
Java version: 25.0.5.1, vendor: Ubuntu, runtime: /usr/lib/jvm/java-25-openjdk-amd64
Default locale: en, platform encoding: UTF-8
OS name: "linux", version: "6.18.33.2-microsoft-standard-wsl2", arch: "amd64", family: "unix"
```

Локал дээр Windows 11 + WSL2 (Ubuntu) ашигласан. Төсөл `maven.compiler.release=17`-оор хөрвүүлэгддэг тул
локал JDK 25 ба CI-ийн JDK 17 (Temurin) хоёр ижил bytecode гаргана.

## CI-ийн хаалганууд (`mvn -B verify`)

1. **Checkstyle** (`validate` үе шат) — кодын хэв маяг (`checkstyle.xml`), тестийн код ч шалгагдана
2. **Surefire** (`test` үе шат) — нэгжийн тестүүд, нэг ч тест унавал улаан
3. **JaCoCo** (`verify` үе шат) — шугамын хамралт **80%-иас доош** бол улаан

Эхлэлийн төлөв (`results/mvn-verify-start.txt`): `You have 0 Checkstyle violations`, `Tests run: 4`,
`All coverage checks have been met`, `BUILD SUCCESS`.

## Хэсэг 1 — Репо ба хамгаалагдсан main

Репо: <https://github.com/B242270001/F.CSA313_Lab15> (public)

`main` дээрх ruleset (Settings → Rules → Rulesets):

- Target: `main` (Default branch), Enforcement: **Active**
- **Require a pull request before merging** — Required approvals: **0** (ганцаараа тул; GitHub авторт өөрийн PR-ыг approve хийлгэдэггүй)
- **Require status checks to pass** — `build` (ci workflow-ийн job)
- **Require branches to be up to date before merging**
- **Block force pushes**
- Bypass list: **хоосон**

Шууд `main` руу push хийх оролдлого татгалзагдсан (`results/direct-push-rejected.txt`):

```text
remote: error: GH013: Repository rule violations found for refs/heads/main.
remote: - Changes must be made through a pull request.
remote: - Required status check "build" is expected.
 ! [remote rejected] main -> main (push declined due to repository rule violations)
error: failed to push some refs to 'https://github.com/B242270001/F.CSA313_Lab15.git'
```

Татгалзсаны дараа локал commit-оо `git reset --hard origin/main`-ээр буцаав; Хэсэг 1-ийн `results/` файлууд PR #1-ээр орсон.

## Хэсэг 2-3 — PR #1: multiply, divide + review

- PR #1: <https://github.com/B242270001/F.CSA313_Lab15/pull/1> (`feature/multiply-divide` → `main`) — multiply, divide + тестүүд, review-ийн inline сэтгэгдэл ба хариултууд
- PR #2: <https://github.com/B242270001/F.CSA313_Lab15/pull/2> (мөн `feature/multiply-divide` → `main`) — PR #1-ийн review-ийн засварууд + `review-ai.md`

- `multiply(a, b)`, `divide(a, b)` (b == 0 → `IllegalArgumentException`) нэмэгдэв.
- Эхний commit-оор 6 тест (multiply: эерэг, 0, сөрөг; divide: үлдэгдэлгүй, таслагдах `divide(-7, 2)`, `assertThrows` 0-д хуваах).
- Review-ийн дараа BVA-ийн хязгаарын тестүүд нэмэгдэж нийт **13 тест** болов (`results/mvn-verify-pr1.txt` — review-ийн засварын дараах гаралт).

**Процессын алдаа (үнэнээр нь):** PR #1 нээгдсэнээс 3 минутын дараа (20:14) review хийгдэхээс өмнө андуурч merge
хийгдсэн. Ruleset-ийн Required approvals = 0 (ганцаараа тул) байсан тул ногоон CI л хангалттай болж GitHub зогсоогоогүй.
Self-review-ийн inline сэтгэгдлүүд (R1–R5) PR нээснээс 1+ цагийн дараа (21:20) PR #1 дээр бичигдэж, засварын
commit-ууд (`780dd29`, `b9be99d`) ижил branch руу push хийгдсэн тул тэдгээрийг `main` руу PR #2-оор оруулав.
Түүхийг force push-оор «засаагүй» — PR #1 дээр энэ тухай тэмдэглэл үлдээв.

### Review-ийн олдворууд (PR #1 дээрх inline сэтгэгдлүүд)

Ганцаараа хийсэн тул PR нээснээс 1+ цагийн дараа «өөр хүний нүдээр» `review-checklist.md`-ээр шалгаж, мөрөн
дээр нь inline сэтгэгдэл бичив. Мөн diff-ийг AI туслахад өгч review хийлгэсэн — гаралт ба шийдвэр бүр `review-ai.md`-д.

| # | Олдвор (файл:мөр) | Checklist-ийн чиглэл | Авторын хариу |
|---|-------------------|----------------------|---------------|
| R1 | `Calculator.java:22` — `multiply(Integer.MAX_VALUE, 2)` overflow-оор чимээгүй `-2` буцаана | 1. Зөв байдал (BVA) | **Зассан** — `Math.multiplyExact`; `multiplyAtIntBoundary`, `multiplyOverflowThrows` тест нэмэв |
| R2 | `Calculator.java:34` — `divide(Integer.MIN_VALUE, -1)` int-д багтахгүй | 1. Зөв байдал (BVA) | **Зассан** — `ArithmeticException` шиднэ; `divideMinValueByMinusOneThrows` тест |
| R3 | `Calculator.java:26` — Javadoc-д таслалтын дүрэм (0 тийш) бичигдээгүй | 3. Уншигдах байдал | **Зассан** — Javadoc-д `divide(-7, 2) == -3` ба `@throws` нэмэв |
| R4 | `CalculatorTest.java:67` — хуваарь сөрөг (`7, -2`) тохиолдол тестгүй | 2. Тестүүд | **Зассан** — `divide(7, -2) == -3` assert нэмэв |
| R5 | `CalculatorTest.java:47` — нэг тестэд хоёр assert | 2. Тестүүд / 3. Уншигдах | **Няцаасан** — `0*9`, `9*0` нь нэг хуваалтын хоёр тал; JUnit унасан мөрийг заадаг тул салгах шаардлагагүй |

### AI review-тэй харьцуулалт (нэмэлт даалгавар)

| | Хүн (self-review) | AI |
|---|---|---|
| Нийт олдвор | 5 | 6 |
| Бодит (зассан) | 4 | 4 |
| Худал дохио / няцаасан | 1 (20%) | 2 (≈33%) |
| Зөвхөн энэ тал олсон | R5 (тестийн бүтэц) | A6 (алдааны мессежийн аюулгүй байдал — худал дохио) |

AI overflow-ийн хоёр хязгаарын утгыг (R1, R2) хүнээс өмнө, маш хурдан барьсан. Харин `divide`-ийг `double`
буцаах болгох санал (A5) нь даалгаврын гэрээг мэдэхгүйгээс үүдсэн худал дохио байв. AI-ийн худал дохионы
хувь (≈33%) Лекц 15-д дурдсан ~25%-тай ойролцоо гарсан нь AI-г эхний шүүлтүүр болгож болох ч эцсийн шийдвэрийг
хүн гаргах ёстойг батлав.

## Хэсэг 4 — PR #3: улаан CI-ийг зориуд үзэх

Удирдамжийн «PR #2» нь энэ репод **PR #3** болсон (PR #2-ын дугаарыг review-ийн засварын PR авсан).

PR #3: <https://github.com/B242270001/F.CSA313_Lab15/pull/3> (`feature/percent` → `main`, 3 commit)

| Commit | CI | Гол мөр (`results/`) |
|--------|----|----------------------|
| 1. `feat: add percentOf (deliberately bad)` | 🔴 Checkstyle | `You have 6 Checkstyle violations.` |
| 2. `style: fix percentOf naming, braces and spacing` | 🔴 JaCoCo | `lines covered ratio is 0.75, but expected minimum is 0.80` |
| 3. `test: cover percentOf including zero denominator` | 🟢 | `All coverage checks have been met.` / `BUILD SUCCESS` |

### 1-р commit — Checkstyle (`results/pr2-1-checkstyle.txt`)

```text
[ERROR] src/main/java/mn/edu/must/sqat/Calculator.java:[45,19] (naming) MethodName: Name 'Percent_Of' must match pattern '^[a-z][a-zA-Z0-9]*$'.
[ERROR] src/main/java/mn/edu/must/sqat/Calculator.java:[46,9] (blocks) NeedBraces: 'if' construct must use '{}'s.
[ERROR] src/main/java/mn/edu/must/sqat/Calculator.java:[47,17] (whitespace) WhitespaceAround: '*' is not followed by whitespace.
[ERROR] src/main/java/mn/edu/must/sqat/Calculator.java:[47,17] (whitespace) WhitespaceAround: '*' is not preceded with whitespace.
[ERROR] src/main/java/mn/edu/must/sqat/Calculator.java:[47,23] (whitespace) WhitespaceAround: '/' is not followed by whitespace.
[ERROR] src/main/java/mn/edu/must/sqat/Calculator.java:[47,23] (whitespace) WhitespaceAround: '/' is not preceded with whitespace.
[ERROR] Failed to execute goal org.apache.maven.plugins:maven-checkstyle-plugin:3.3.1:check (checkstyle-check) on project lab15-review-ci: You have 6 Checkstyle violations.
```

### 2-р commit — JaCoCo (`results/pr2-2-coverage.txt`)

```text
[INFO] You have 0 Checkstyle violations.
[INFO] Tests run: 13, Failures: 0, Errors: 0, Skipped: 0
[WARNING] Rule violated for bundle lab15-review-ci: lines covered ratio is 0.75, but expected minimum is 0.80
[INFO] BUILD FAILURE
```

`percentOf`-ийн 3 мөр тестгүй тул 12 мөрөөс 9 нь хамрагдаж 9/12 = 0.75 болов. (Удирдамжид 0.70 гэж бичсэн нь
review-гүй үеийн 7 мөрийн кодтой тохирно; манай `divide` review-ийн дараа MIN_VALUE шалгалтын 2 мөр нэмэгдсэн.)

### 3-р commit — ногоон (`results/pr2-3-green.txt`)

```text
[INFO] You have 0 Checkstyle violations.
[INFO] Tests run: 16, Failures: 0, Errors: 0, Skipped: 0
[INFO] All coverage checks have been met.
[INFO] BUILD SUCCESS
```

### Яагаад эхний логт JaCoCo гараагүй вэ? (Maven lifecycle)

Maven-ий default lifecycle нь `validate → compile → test → package → verify` гэсэн дарааллаар үе шат бүрийг
өмнөхийнх нь амжилттай дууссаны дараа л ажиллуулдаг. Checkstyle `validate` үе шатанд холбогдсон тул зөрчил
олмогц build тэр дороо зогсож, хөрвүүлэлт, Surefire-ийн тестүүд, `verify` үе шатны JaCoCo `check` огт ажиллаагүй.
Тиймээс нэг commit-д хэд хэдэн хаалга унах ёстой байсан ч бид зөвхөн хамгийн эхний унасан хаалгыг хардаг —
хэв маягийг засмагц л дараагийн (хамралтын) хаалга ил гарсан.

## Дүгнэлт

Review нь CI-ийн барьж чадахгүй зүйлсийг олсон: `multiply`-ийн int overflow, `divide(Integer.MIN_VALUE, -1)` гэсэн
хязгаарын утгууд нь Checkstyle-ыг давж, бүх тестийг ногоон, хамралтыг 100%-д хүргэж байсан ч гэсэн буруу үр дүн
буцаадаг байсан — хамралт өндөр байх нь зөв байдлыг баталдаггүй. Эсрэгээр CI нь хүн анзааралгүй өнгөрөөж болох
механик алдааг (6 Checkstyle зөрчил, тестгүй 3 мөр) секундэд, алдаагүй, ядрахгүйгээр барьж, merge товчийг түгжсэн.
Лекц 15-ын «жижиг PR, түргэн эргэлт» зарчим батлагдсан: PR бүр 100 мөрөөс бага байсан тул review-г 1-2 минутанд
бүрэн уншиж, мөр бүр дээр тодорхой асуулт тавьж чадсан. Мөн PR #3 дээр commit бүрийн Checks түүх улаанаас
ногоон руу хэрхэн шилжсэнийг харуулсан нь асуудлыг нэг нэгээр нь тусгаарлах давуу талтай байлаа.
PR #1-ийг review-ээс өмнө андуурч merge хийсэн маань Required approvals = 0 үед ruleset зөвхөн CI-г хамгаалдаг,
review-г хамгаалдаггүйг бодитоор харуулсан — багаар ажиллахад approvals ≥ 1 заавал хэрэгтэй.
Ганцаараа хийхэд «өөр хүний нүд» дутуу байсныг AI review хэсэгчлэн нөхсөн ч худал дохиог шүүх хүний шийдвэр шаардлагатай байв.
Цаашид курсын төслүүддээ хамгаалагдсан main, PR template, `mvn verify` CI-г заавал хэрэглэнэ.

## Локал ажиллуулах

```bash
mvn -B verify
```

## Review

PR бүрийг `review-checklist.md`-ээр шалгана. AI review-ийн гаралт: `review-ai.md`.
