
# Lab 12 — Загварт суурилсан тест ба Mini Model Checker

## Оюутны мэдээлэл

- **Оюутан:** Э. Мөнх-Очир
- **Оюутны код:** B232270022
- **Хичээл:** F.CSA313 — Программ хангамжийн чанарын баталгаа ба тест
- **Java:** OpenJDK 25.0.2
- **Maven:** Apache Maven 3.9.12

## A хэсэг — Finite State Machine (FSM)

### Төлөвүүд

| Төлөв | Тайлбар |
|---|---|
| IDLE | Зоос ороогүй, бохь байгаа |
| READY | Зоос орсон, бохь авахад бэлэн |
| SOLD_OUT | Бохь дууссан |

### FSM диаграм

```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]

    IDLE --> READY : insertCoin [true] / hasCoin=true
    IDLE --> IDLE : ejectCoin [true] / false
    IDLE --> IDLE : turnCrank [true] / false
    IDLE --> IDLE : refill(n) [n > 0] / gumballs+=n

    READY --> READY : insertCoin [true] / false
    READY --> IDLE : ejectCoin [true] / hasCoin=false
    READY --> IDLE : turnCrank [gumballs > 1] / dispense, hasCoin=false
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / dispense
    READY --> READY : refill(n) [n > 0] / gumballs+=n

    SOLD_OUT --> SOLD_OUT : insertCoin [true] / false
    SOLD_OUT --> SOLD_OUT : ejectCoin [true] / false
    SOLD_OUT --> SOLD_OUT : turnCrank [true] / false
    SOLD_OUT --> IDLE : refill(n) [n > 0] / gumballs+=n
```
