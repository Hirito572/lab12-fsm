
# Lab 12 — Загварт суурилсан тест ба Mini Model Checker

## Оюутны мэдээлэл

- **Оюутан:** Э. Мөнх-Очир
- **Оюутны код:** B232270022
- **Хичээл:** F.CSA313 — Программ хангамжийн чанарын баталгаа ба тест
- **Java:** OpenJDK 25.0.2
- **Maven:** Apache Maven 3.9.12

## Орчны хувилбарын мэдээлэл

### Java version

Команд:

```bash
java -version
```

Гаралт:

```text
openjdk version "25.0.2" 2026-01-20
OpenJDK Runtime Environment Homebrew (build 25.0.2)
OpenJDK 64-Bit Server VM Homebrew (build 25.0.2, mixed mode, sharing)
```

### Maven version

Команд:

```bash
mvn -version
```

Гаралт:

```text
Apache Maven 3.9.12 (848fbb4bf2d427b72bdb2471c22fced7ebd9a7a1)
Maven home: /opt/homebrew/Cellar/maven/3.9.12/libexec
Java version: 25.0.2, vendor: Homebrew, runtime: /opt/homebrew/Cellar/openjdk/25.0.2/libexec/openjdk.jdk/Contents/Home
Default locale: en_US, platform encoding: UTF-8
OS name: "mac os x", version: "27.2.1", arch: "aarch64", family: "mac"
```


## A хэсэг — Finite State Machine (FSM)

### 1. Төлөвүүд (States)

Gumball Machine систем нь дараах 3 төлөвтэй.

| Төлөв | Тайлбар |
|---|---|
| IDLE | Зоос ороогүй, бохь байгаа |
| READY | Зоос орсон, бохь авахад бэлэн |
| SOLD_OUT | Бохь дууссан |

### 2. Эхлэлийн нөхцөл (Initial Conditions)

Систем үүсэх үед бохины тооноос хамаарч эхний төлөв тодорхойлогдоно.

- `n > 0` бол `IDLE` төлөвт эхэлнэ.
- `n == 0` бол `SOLD_OUT` төлөвт эхэлнэ.

### 3. FSM диаграм

```mermaid
stateDiagram-v2
    direction LR

    [*] --> IDLE : n > 0
    [*] --> SOLD_OUT : n == 0

    IDLE --> READY : insertCoin / hasCoin=true
    IDLE --> IDLE : ejectCoin (ignored)
    IDLE --> IDLE : turnCrank (ignored)
    IDLE --> IDLE : refill(n > 0)

    READY --> READY : insertCoin (ignored)
    READY --> IDLE : ejectCoin / hasCoin=false
    READY --> IDLE : turnCrank [gumballs > 1] / dispense, hasCoin=false
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / dispense, hasCoin=false
    READY --> READY : refill(n > 0)

    SOLD_OUT --> SOLD_OUT : insertCoin (ignored)
    SOLD_OUT --> SOLD_OUT : ejectCoin (ignored)
    SOLD_OUT --> SOLD_OUT : turnCrank (ignored)
    SOLD_OUT --> IDLE : refill(n > 0)
```

### 4. Шилжилтийн тайлбар (Transitions)

| № | Одоогийн төлөв | Үйлдэл | Дараагийн төлөв |
|---:|---|---|---|
| 1 | IDLE | insertCoin | READY |
| 2 | IDLE | ejectCoin | IDLE |
| 3 | IDLE | turnCrank | IDLE |
| 4 | IDLE | refill(n > 0) | IDLE |
| 5 | READY | insertCoin | READY |
| 6 | READY | ejectCoin | IDLE |
| 7 | READY | turnCrank (gumballs > 1) | IDLE |
| 8 | READY | turnCrank (gumballs == 1) | SOLD_OUT |
| 9 | READY | refill(n > 0) | READY |
| 10 | SOLD_OUT | insertCoin | SOLD_OUT |
| 11 | SOLD_OUT | ejectCoin | SOLD_OUT |
| 12 | SOLD_OUT | turnCrank | SOLD_OUT |
| 13 | SOLD_OUT | refill(n > 0) | IDLE |

### 5. Тайлбар

- `insertCoin` — зоос оруулах.
- `ejectCoin` — зоос буцаах.
- `turnCrank` — бохь авах хөшүүрэг эргүүлэх.
- `refill(n)` — машинд бохь нэмэх.
- `ignored` — тухайн төлөвт үйлдэл хийгдэхгүй.
- `dispense` — бохь гаргах.
- `hasCoin=false` — зоос машинд байхгүй болох.
- `gumballs > 1` болон `gumballs == 1` нь `turnCrank` үйлдлийн guard нөхцөлүүд юм.

**Нууц алдааны тэмдэглэл:** Сүүлийн бохь зарагдах үед `hasCoin=false` болох ёстой боловч Starter кодонд энэ үйлдэл дутуу байгааг D хэсэгт засна.
