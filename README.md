# Lab 12 — Загварт суурилсан тест ба Mini Model Checker

## 1. Оюутны мэдээлэл

| Мэдээлэл | Утга |
|---|---|
| Оюутны нэр | Э. Мөнх-Очир |
| Оюутны код | B232270022 |
| Хичээл | F.CSA313 — Программ хангамжийн чанарын баталгаа ба тест |
| Лабораторийн ажил | Lab 12 — Загварт суурилсан тест ба Mini Model Checker |
| Программчлалын хэл | Java |
| Тестийн framework | JUnit 5 |
| Build tool | Apache Maven |
| Үйлдлийн систем | macOS 27.2.1 |
| Архитектур | aarch64 |

### 1.1. Java хувилбар

Шалгах команд:

```bash
java -version
```

Бодит терминалын гаралт:

```text
openjdk version "25.0.2" 2026-01-20
OpenJDK Runtime Environment Homebrew (build 25.0.2)
OpenJDK 64-Bit Server VM Homebrew (build 25.0.2, mixed mode, sharing)
```

### 1.2. Maven хувилбар

Шалгах команд:

```bash
mvn -version
```

Бодит терминалын гаралт:

```text
Apache Maven 3.9.12 (848fbb4bf2d427b72bdb2471c22fced7ebd9a7a1)
Maven home: /opt/homebrew/Cellar/maven/3.9.12/libexec
Java version: 25.0.2, vendor: Homebrew, runtime: /opt/homebrew/Cellar/openjdk/25.0.2/libexec/openjdk.jdk/Contents/Home
Default locale: en_US, platform encoding: UTF-8
OS name: "mac os x", version: "27.2.1", arch: "aarch64", family: "mac"
```

### 1.3. Maven төслийн тохиргоо

- Java compiler release: 17
- JUnit Jupiter: 5.10.2
- Maven Surefire Plugin: 3.2.5

---

## 2. Лабораторийн ажлын зорилго

Энэхүү лабораторийн ажлын зорилго нь төлөвт суурилсан системийг Finite State Machine (FSM) загвараар дүрслэх, загвараас шилжилтийн тест боловсруулах, мөн Mini Model Checker ашиглан системийн боломжит үйлдлийн дарааллууд болон инвариантуудыг шалгахад оршино.

Энэ лабораторийн хүрээнд Gumball Machine буюу бохь олгодог машины системийг загвар болгон ашигласан.

Гүйцэтгэсэн үндсэн ажлууд:

1. Gumball Machine системийн FSM диаграмм боловсруулах.
2. FSM загварын шилжилт бүрд тохирсон JUnit тест бичих.
3. Бүх боломжит үйлдлийн дарааллыг тодорхой гүн хүртэл шалгах Mini Model Checker хэрэгжүүлэх.
4. Зориудаар суулгасан алдааг илрүүлэх.
5. Counterexample ашиглан regression test бичих.
6. Алдааг засаж, бүх тест болон Model Checker-ийг дахин ажиллуулах.

---

## 3. Системийн тайлбар

Gumball Machine нь хэрэглэгч зоос хийж, товчлуур эргүүлэн бохь авдаг систем юм.

### 3.1. Системийн төлөвүүд

| Төлөв | Тайлбар |
|---|---|
| `IDLE` | Машинд бохь байгаа бөгөөд хэрэглэгч зоос хийгээгүй. |
| `READY` | Хэрэглэгч зоос хийсэн бөгөөд бохь авах боломжтой. |
| `SOLD_OUT` | Машинд бохь үлдээгүй. |

### 3.2. Системийн үйлдлүүд

| Үйлдэл | Тайлбар |
|---|---|
| `insertCoin` | Зоос хийх. |
| `ejectCoin` | Оруулсан зоосыг буцаах. |
| `turnCrank` | Товчлуур эргүүлж бохь авах. |
| `refill(n)` | Машинд `n` ширхэг бохь нэмэх. |

### 3.3. Системийн инвариантууд

Систем ямар ч үйлдлийн дараа дараах нөхцөлүүдийг хангах ёстой.

**I1 — Бохьны тоо сөрөг биш байх**

```java
gumballs >= 0
```

**I2 — Бохь дууссан үед SOLD_OUT төлөвтэй байх**

```java
(state == SOLD_OUT) == (gumballs == 0)
```

**I3 — Зоос байгаа эсэх нь READY төлөвтэй тохирч байх**

```java
hasCoin == (state == READY)
```

---

## 4. Part A — FSM загвар боловсруулах

### 4.1. FSM диаграмм

Доорх Mermaid диаграммд системийн гурван төлөв, эхний хоёр нөхцөл, 13 шилжилт, үл тоомсорлогдох үйлдлүүд болон `turnCrank`-ийн guard нөхцөлүүдийг харуулав.

```mermaid
stateDiagram-v2
    [*] --> IDLE: new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT: new GumballMachine(n) [n == 0]

    IDLE --> READY: insertCoin / hasCoin=true, return true
    IDLE --> IDLE: ejectCoin / ignored, return false
    IDLE --> IDLE: turnCrank / ignored, return false
    IDLE --> IDLE: refill(n > 0) / add gumballs

    READY --> READY: insertCoin / return extra coin, false
    READY --> IDLE: ejectCoin / return coin, true
    READY --> IDLE: turnCrank [gumballs > 1] / dispense, true
    READY --> SOLD_OUT: turnCrank [gumballs == 1] / dispense last, true
    READY --> READY: refill(n > 0) / add gumballs

    SOLD_OUT --> SOLD_OUT: insertCoin / return coin, false
    SOLD_OUT --> SOLD_OUT: ejectCoin / ignored, false
    SOLD_OUT --> SOLD_OUT: turnCrank / ignored, false
    SOLD_OUT --> IDLE: refill(n > 0) / add gumballs
```

### 4.2. Шилжилтийн хүснэгт

FSM загвар нь нийт 13 шилжилт болон 2 эхний төлөвийн нөхцөлтэй.

| № | Эх төлөв | Event | Guard | Очих төлөв | Тестийн нэр |
|---:|---|---|---|---|---|
| 1 | IDLE | `insertCoin` | — | READY | `testInsertCoinFromIdle` |
| 2 | IDLE | `ejectCoin` | — | IDLE | `testEjectCoinFromIdle` |
| 3 | IDLE | `turnCrank` | — | IDLE | `testTurnCrankFromIdle` |
| 4 | IDLE | `refill(n)` | `n > 0` | IDLE | `testRefillFromIdle` |
| 5 | READY | `insertCoin` | — | READY | `testInsertCoinFromReady` |
| 6 | READY | `ejectCoin` | — | IDLE | `testEjectCoinFromReady` |
| 7 | READY | `turnCrank` | `gumballs > 1` | IDLE | `testTurnCrankWithMoreThanOneGumball` |
| 8 | READY | `turnCrank` | `gumballs == 1` | SOLD_OUT | `testTurnCrankWithLastGumball` |
| 9 | READY | `refill(n)` | `n > 0` | READY | `testRefillFromReady` |
| 10 | SOLD_OUT | `insertCoin` | — | SOLD_OUT | `testInsertCoinFromSoldOut` |
| 11 | SOLD_OUT | `ejectCoin` | — | SOLD_OUT | `testEjectCoinFromSoldOut` |
| 12 | SOLD_OUT | `turnCrank` | — | SOLD_OUT | `testTurnCrankFromSoldOut` |
| 13 | SOLD_OUT | `refill(n)` | `n > 0` | IDLE | `testRefillFromSoldOut` |
| 14 | Эхний төлөв | Constructor | `n > 0` | IDLE | `testInitialStateIdle` |
| 15 | Эхний төлөв | Constructor | `n == 0` | SOLD_OUT | `testInitialStateSoldOut` |

### 4.3. Үл тоомсорлогдох болон хүчингүй үйлдлүүд

Зарим үйлдэл системийн төлөвийг өөрчлөхгүй бөгөөд `false` буцаана.

| Эх төлөв | Үйлдэл | Үр дүн |
|---|---|---|
| IDLE | `ejectCoin` | Үл тоомсорлоно, `false` |
| IDLE | `turnCrank` | Үл тоомсорлоно, `false` |
| READY | `insertCoin` | Илүү зоосыг буцаана, `false` |
| SOLD_OUT | `insertCoin` | Зоосыг буцаана, `false` |
| SOLD_OUT | `ejectCoin` | Үл тоомсорлоно, `false` |
| SOLD_OUT | `turnCrank` | Үл тоомсорлоно, `false` |
| Дурын төлөв | `refill(n <= 0)` | Өөрчлөлтгүй, `false` |

`refill(n <= 0)` нь 13 үндсэн шилжилтийн тоонд орохгүй. Учир нь энэ нь амжилттай refill шилжилт биш, хүчингүй оролтын үед төлөв өөрчлөгдөхгүй байх нөхцөл юм.

### 4.4. Эхний төлөвийн нөхцөл

| № | Эхний нөхцөл | Эхний төлөв |
|---:|---|---|
| 1 | `gumballs > 0` | IDLE |
| 2 | `gumballs == 0` | SOLD_OUT |

### 4.5. Part A-ийн үр дүн

FSM диаграммд гурван төлөв, 13 шилжилт болон 2 эхний төлөвийн нөхцөлийг дүрсэлсэн. Мөн үл тоомсорлогдох үйлдлүүд, `refill(n <= 0)` хүчингүй оролт болон `turnCrank` үйлдлийн хоёр guard нөхцөлийг тусгасан.

---

## 5. Part B — Transition-based Testing

### 5.1. Тестийн зорилго

FSM загварын шилжилт бүрийг шалгахын тулд JUnit 5 ашиглан тусдаа тестүүд боловсруулсан.

Тест бүр дараах гурван үндсэн алхамтай:

1. **Setup:** Системийг шаардлагатай эхний төлөвт хүргэх.
2. **Event:** Шалгах үйлдлийг гүйцэтгэх.
3. **Assertion:** Очих төлөв, үйлдлийн буцаах утга болон шаардлагатай үед бохьны тоо, олгосон бохьны тоог шалгах.

### 5.2. Шилжилт ба тестийн харгалзаа

4.2-р хэсгийн хүснэгтэд 13 шилжилт болон 2 эхний төлөвийн тестийг тус бүрээр нь харуулсан.

Шилжилт бүрд тусдаа JUnit тест бичсэн. Ингэснээр нэг том тест дотор олон үйлдэл холихгүйгээр тухайн шилжилтийн үр дүнг тусад нь шалгах боломжтой болсон.

### 5.3. Нэмэлт тестүүд

Үндсэн шилжилтийн тестүүдээс гадна дараах оролт болон инвариантын нөхцөлүүдийг шалгасан.

| Тестийн нэр | Шалгах нөхцөл |
|---|---|
| `testRefillWithZero` | Тэг хэмжээний бохь нэмэхэд үйлдэл амжилтгүй байх |
| `testRefillWithNegativeValue` | Сөрөг хэмжээний бохь нэмэхэд үйлдэл амжилтгүй байх |
| `testNegativeInitialGumballs` | Сөрөг эхний бохьны тоо зөвшөөрөгдөхгүй байх |
| `testInvariantI1` | Бохьны тоо сөрөг болохгүй байх |
| `testInvariantI2` | Бохьны тоо тэг үед SOLD_OUT төлөвтэй байх |
| `testInvariantI3` | READY төлөв ба hasCoin утга хоорондоо тохирч байх |

### 5.4. B хэсгийн тестийн үр дүн

Тестүүдийг зориудаар алдаатай starter implementation дээр ажиллуулсан.

Үр дүн:

| Үзүүлэлт | Үр дүн |
|---|---:|
| Нийт тест | 21 |
| Амжилттай | 19 |
| Амжилтгүй | 2 |
| Алдаа | 0 |
| Төлөв | BUILD FAILURE |

Амжилтгүй болсон тестүүд:

1. `testInvariantI3`
2. `testTurnCrankWithLastGumball`

Эдгээр тест сүүлийн бохь олгогдох үед `hasCoin` утга `false` болж шинэчлэгдэхгүй байгааг илрүүлсэн.

Үр дүнг `results/mvn-test-B.txt` файлд хадгалсан.

### 5.5. B хэсгийн тест юу баталсан, юуг баталж чадаагүй вэ?

Transition-based testing нь FSM загварт тодорхойлсон шилжилтүүдийг тус бүрээр нь шалгаж, шилжилтийн үр дүн болон төлөвийн өөрчлөлт зөв эсэхийг баталгаажуулсан. Энэ лабораторийн тохиолдолд `testTurnCrankWithLastGumball` болон `testInvariantI3` тестүүд зориуд суулгасан алдааг илрүүлсэн.

Гэхдээ шилжилтийн тестүүд нь бүх боломжит үйлдлийн дарааллыг автоматаар үүсгэж шалгадаггүй. Иймээс урт дараалал эсвэл олон үйлдлийн нийлмэл үр дүнг бүрэн баталгаажуулахын тулд Model Checker ашигласан.

---

## 6. Part C — Mini Model Checker

### 6.1. Model Checker-ийн зорилго

Mini Model Checker нь системийн боломжит үйлдлийн дарааллуудыг автоматаар үүсгэж, дараалал бүрийн дараа системийн инвариантуудыг шалгана.

Checker-ийг `ExplorerTest.java` файлд JUnit тест хэлбэрээр хэрэгжүүлсэн.

Шалгалтын параметрүүд:

| Үзүүлэлт | Утга |
|---|---|
| Үйлдлүүд | `insertCoin`, `ejectCoin`, `turnCrank`, `refill(2)` |
| Эхний бохьны тоо | 0, 1, 3 |
| Хамгийн их гүн | 5 |
| Үйлдлийн төрөл | 4 |
| Эхний нөхцөлийн тоо | 3 |

### 6.2. Шалгах инвариантууд

**I1 — Бохьны тоо сөрөг биш байх**

```java
gumballs >= 0
```

**I2 — Бохь дууссан үед SOLD_OUT төлөвтэй байх**

```java
(state == SOLD_OUT) == (gumballs == 0)
```

**I3 — Зоос байгаа эсэх READY төлөвтэй тохирч байх**

```java
hasCoin == (state == READY)
```

### 6.3. Шалгалтын нийт дарааллын тоо

Нэг эхний нөхцөлд 0-ээс 5 хүртэлх гүнтэй бүх боломжит дарааллыг шалгасан.

```text
4^0 + 4^1 + 4^2 + 4^3 + 4^4 + 4^5
= 1 + 4 + 16 + 64 + 256 + 1024
= 1365
```

Гурван өөр эхний нөхцөлтэй тул:

```text
1365 × 3 = 4095 executions
```

### 6.4. Алдаатай систем дээрх үр дүн

Model Checker-ийг зориудаар алдаатай implementation дээр ажиллуулахад дараах үр дүн гарсан.

```text
Maximum depth: 5
Total executions: 4095
Violation count: 196

Shortest counterexample:
Initial gumballs: 1
Sequence: [insertCoin, turnCrank]
Violations: [I3 violated]
```

Үр дүн:

| Үзүүлэлт | Тоо |
|---|---:|
| Хамгийн их гүн | 5 |
| Нийт шалгасан гүйцэтгэл | 4095 |
| Инвариант зөрчил илэрсэн гүйцэтгэл | 196 |
| Хамгийн богино counterexample-ийн урт | 2 |

Үр дүнг `results/checker-bug.txt` файлд хадгалсан.

### 6.5. Counterexample-ийн тайлбар

Хамгийн богино counterexample нь:

```text
Initial gumballs: 1
Sequence: [insertCoin, turnCrank]
Violation: I3
```

Алдаа дараах байдлаар илэрсэн.

1. Машинд нэг ширхэг бохь байна. Эхний төлөв `IDLE`.
2. Хэрэглэгч `insertCoin` үйлдлийг гүйцэтгэнэ.
3. Систем `READY` төлөвт шилжиж, `hasCoin = true` болно.
4. Хэрэглэгч `turnCrank` үйлдлийг гүйцэтгэнэ.
5. Сүүлийн бохь олгогдож, систем `SOLD_OUT` төлөвт шилжинэ.
6. Гэвч алдаатай implementation-д `hasCoin` утга `true` хэвээр үлдэнэ.

Ингэснээр:

```java
hasCoin == (state == READY)
```

гэсэн I3 инвариант зөрчигдөнө. Учир нь систем `SOLD_OUT` төлөвтэй боловч `hasCoin == true` байна.

### 6.6. B болон C хэсгийн ялгаа

B хэсгийн Transition-based testing нь загварт тодорхойлсон шилжилт бүрийг тусад нь шалгасан. Энэ лабораторийн хувьд хоёр тест алдааг шууд илрүүлсэн.

C хэсгийн Mini Model Checker нь үйлдлүүдийн бүх боломжит дарааллыг 0–5 гүн хүртэл үүсгэж, дараалал бүрийн дараа инвариантуудыг шалгасан. Ингэснээр зөвхөн нэг шилжилтийн үр дүнг бус, олон үйлдлийн дарааллын нийлмэл үр дүнг шалгах боломжтой болсон.

Үр дүнд нь checker нь 4095 гүйцэтгэлээс 196 инвариантын зөрчил илрүүлж, хамгийн богино counterexample-ийг олсон.

---

## 7. Part D — Regression Testing ба Bug Fix

### 7.1. D1 — Regression test нэмэх

C хэсгээс илэрсэн counterexample-ийг ашиглан `GumballMachineTest.java` файлд дараах regression test-ийг нэмсэн.

```java
testRegressionLastGumballMustClearCoin
```

Тестийн үндсэн алхмууд:

1. Нэг ширхэг бохьтой машин үүсгэх.
2. `insertCoin` үйлдлийг гүйцэтгэх.
3. `turnCrank` үйлдлийг гүйцэтгэх.
4. Машин `SOLD_OUT` төлөвт шилжсэнийг шалгах.
5. Бохьны тоо 0 болсныг шалгах.
6. `dispensed` утга 1 болсныг шалгах.
7. `hasCoin` утга `false` болсныг шалгах.

Regression test-ийг алдаатай код дээр ажиллуулахад амжилтгүй болсон.

**D1 үр дүн:**

| Үзүүлэлт | Үр дүн |
|---|---:|
| Нийт тест | 22 |
| Амжилттай | 19 |
| Амжилтгүй | 3 |
| Алдаа | 0 |
| Төлөв | BUILD FAILURE |

Амжилтгүй болсон тестүүд:

- `testRegressionLastGumballMustClearCoin`
- `testInvariantI3`
- `testTurnCrankWithLastGumball`

Энэ үр дүн нь шинэ regression test өмнө нь Model Checker-ээр илэрсэн алдааг дахин баталгаажуулж байгааг харуулсан.

Үр дүнг `results/mvn-test-regression-red.txt` файлд хадгалсан.

### 7.2. D2 — Алдааг засах

Алдааг `GumballMachine.java` файлын `turnCrank()` методод зассан.

Алдаатай implementation-д сүүлийн бохь олгогдох үед `state` утгыг `SOLD_OUT` болгож өөрчилдөг байсан боловч `hasCoin` утгыг `false` болгож шинэчлээгүй.

**Засварын diff:**

```diff
 if (gumballs > 0) {
     hasCoin = false;
     state = State.IDLE;
 } else {
+    hasCoin = false;
     state = State.SOLD_OUT;
 }
```

Засварын дараа сүүлийн бохь олгогдох үед `hasCoin` утгыг `false` болгож, системийн төлөв болон зоосны төлөвийг хооронд нь нийцүүлсэн.

### 7.3. Засварын дараах Model Checker-ийн үр дүн

Засвар хийсний дараа Mini Model Checker-ийг дахин ажиллуулсан.

```text
Maximum depth: 5
Total executions: 4095
Violation count: 0
No counterexample found.
BUILD SUCCESS
```

| Үзүүлэлт | Засварын дараах үр дүн |
|---|---:|
| Хамгийн их гүн | 5 |
| Нийт гүйцэтгэл | 4095 |
| Инвариантын зөрчил | 0 |
| Төлөв | BUILD SUCCESS |

Үр дүнг `results/checker-clean.txt` файлд хадгалсан.

### 7.4. Эцсийн JUnit тестийн үр дүн

Засварын дараа бүх тестийг дахин ажиллуулсан.

```text
GumballMachineTest:
Tests run: 22, Failures: 0, Errors: 0, Skipped: 0

ExplorerTest:
Tests run: 1, Failures: 0, Errors: 0, Skipped: 0

Total:
Tests run: 23, Failures: 0, Errors: 0, Skipped: 0

BUILD SUCCESS
```

| Үзүүлэлт | Үр дүн |
|---|---:|
| Нийт тест | 23 |
| Амжилттай | 23 |
| Амжилтгүй | 0 |
| Алдаа | 0 |
| Төлөв | BUILD SUCCESS |

Эцсийн үр дүнг `results/mvn-test-final.txt` файлд хадгалсан.

### 7.5. “Гүн 5-д зөрчилгүй” гэдэг нь алдаагүй гэсэн баталгаа мөн үү?

Үгүй. Энэ нь зөвхөн сонгосон эхний нөхцөлүүд, дөрвөн үйлдэл болон 0–5 хүртэлх гүний хүрээнд шалгасан 4095 гүйцэтгэлд инвариантын зөрчил илрээгүй гэсэн үг юм. Гүн 5-аас урт дараалал, өөр үйлдэл, өөр эхний нөхцөл болон загварт ороогүй зан төлөвийг энэ шалгалт баталгаажуулахгүй. Иймээс үр дүнг тухайн шалгасан хүрээнд зөрчил илрээгүй гэж ойлгоно.

---

## 8. Төслийн бүтэц

```text
lab12-fsm/
├── .gitignore
├── pom.xml
├── README.md
│
├── src/
│   ├── main/
│   │   └── java/
│   │       └── mn/
│   │           └── edu/
│   │               └── must/
│   │                   └── sqat/
│   │                       └── GumballMachine.java
│   │
│   └── test/
│       └── java/
│           └── mn/
│               └── edu/
│                   └── must/
│                       └── sqat/
│                           ├── GumballMachineTest.java
│                           └── ExplorerTest.java
│
└── results/
    ├── mvn-test-B.txt
    ├── checker-bug.txt
    ├── mvn-test-regression-red.txt
    ├── checker-clean.txt
    └── mvn-test-final.txt
```

---

## 9. Git commit-ийн түүх

Төслийг үе шаттайгаар Git-д commit хийсэн.

| Commit | Тайлбар |
|---|---|
| `a5ab991` | Starter project үүсгэсэн |
| `7449a4d` | Gumball Machine FSM диаграмм нэмсэн |
| `a49dea3` | Java болон Maven орчны хувилбаруудыг баримтжуулсан |
| `194204b` | FSM загвар болон шилжилтүүдийг баримтжуулсан |
| `f350180` | FSM transition болон invariant тестүүд нэмсэн |
| `4f47d59` | Bounded FSM Model Checker нэмсэн |
| `ce710bf` | Counterexample-д regression test нэмсэн |
| `dfbf38e` | Сүүлийн бохь олгох үеийн зоосны төлөвийн алдааг зассан |
| `ce3a1fb` | FSM transition тестийн үр дүнг хадгалсан |

---

## 10. Дүгнэлт

Энэхүү лабораторийн ажлаар Gumball Machine системийг FSM загвараар дүрсэлж, загварт суурилсан шилжилтийн тестүүд боловсрууллаа. Transition-based testing нь системийн 13 шилжилт болон эхний хоёр төлөвийн нөхцөлийг тус тусад нь шалгаж, сүүлийн бохь олгогдох үеийн алдааг илрүүлсэн. Mini Model Checker нь гурван өөр эхний нөхцөлөөс дөрвөн төрлийн үйлдлийг ашиглан 0–5 гүний хүрээнд нийт 4095 гүйцэтгэлийг шалгаж, 196 инвариантын зөрчил илрүүлсэн. Шалгалтаар `[insertCoin, turnCrank]` гэсэн хамгийн богино counterexample олдож, сүүлийн бохь олгогдсоны дараа `hasCoin` утга шинэчлэгдэхгүй байгааг тогтоосон. Уг counterexample-д үндэслэн regression test бичиж, алдаатай код дээр тест амжилтгүй болж байгааг баталгаажуулсан. Дараа нь `turnCrank()` методыг засаж, Model Checker-ийг дахин ажиллуулахад 4095 гүйцэтгэлд инвариантын зөрчил илрээгүй бөгөөд эцсийн JUnit шалгалтаар 23 тест бүгд амжилттай болсон. Загвараас тест гаргах арга нь тодорхой шилжилтүүдийг шалгахад, харин инвариант шалгах арга нь олон үйлдлийн дарааллын дараах системийн төлөвийн зөв байдлыг шалгахад тусалдаг. TLA+ зэрэг formal specification болон model checking хэрэгслүүд нь энэ лабораторийн Mini Model Checker-ийн санааг илүү том систем, илүү олон төлөв, үйлдэл болон инвариантуудад өргөжүүлэн ашиглах боломж олгодог.

---

## 11. Туршилтыг ажиллуулах

### 11.1. Бүх тестийг ажиллуулах

```bash
mvn clean test
```

### 11.2. Mini Model Checker-ийг ажиллуулах

```bash
mvn -Dtest=ExplorerTest test
```

### 11.3. Эцсийн үр дүнг хадгалах

```bash
mvn clean test 2>&1 | tee results/mvn-test-final.txt
```

Бүх тест амжилттай ажилласан тохиолдолд дараах үр дүн гарна.

```text
Tests run: 23, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```
