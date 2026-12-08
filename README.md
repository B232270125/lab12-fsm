# Лаб 12: Төлөвийн машин (GumballMachine)

- Овог нэр: А.Адъяахүү
- Оюутны код: B232270125

```text
$ java -version
openjdk version "17.0.21.1" 2026-11-17
OpenJDK Runtime Environment (build 17.0.21.1+2-1-26.04.1-Ubuntu)
OpenJDK 64-Bit Server VM (build 17.0.21.1+2-1-26.04.1-Ubuntu, mixed mode, sharing)
$ mvn -version
Apache Maven 3.9.12
Maven home: /usr/share/maven
Java version: 17.0.21.1, vendor: Ubuntu, runtime: /usr/lib/jvm/java-17-openjdk-amd64
Default locale: en, platform encoding: UTF-8
OS name: "linux", version: "6.18.58.1-microsoft-standard-wsl2", arch: "amd64", family: "unix"
```

## A. Төлөвийн машины диаграм

```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]

    IDLE --> READY : insertCoin / hasCoin=true (true)
    IDLE --> IDLE : ejectCoin / үл тоомсорлоно (false)
    IDLE --> IDLE : turnCrank / үл тоомсорлоно (false)
    IDLE --> IDLE : refill(n) [n > 0] / gumballs+=n (true)

    READY --> READY : insertCoin / илүү зоосыг буцаана (false)
    READY --> IDLE : ejectCoin / зоос буцаана, hasCoin=false (true)
    READY --> IDLE : turnCrank [gumballs > 1] / бохь гаргана, hasCoin=false (true)
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / бохь гаргана, hasCoin=false (true)
    READY --> READY : refill(n) [n > 0] / gumballs+=n (true)

    SOLD_OUT --> SOLD_OUT : insertCoin / зоосыг шууд буцаана (false)
    SOLD_OUT --> SOLD_OUT : ejectCoin / үл тоомсорлоно (false)
    SOLD_OUT --> SOLD_OUT : turnCrank / үл тоомсорлоно (false)
    SOLD_OUT --> IDLE : refill(n) [n > 0] / gumballs+=n (true)
```

`refill(n <= 0)` дурын төлөвт `false` буцаах бөгөөд юу ч өөрчлөхгүй.

## B. Шилжилтийн 100% хамралттай тестүүд

| № | Эх төлөв | Event | Guard | Очих төлөв | Тестийн нэр |
|---|----------|-------|-------|------------|-------------|
| Э1 | [*] | new GumballMachine(n) | n > 0 | IDLE | `init_withGumballs_isIdle` |
| Э2 | [*] | new GumballMachine(n) | n == 0 | SOLD_OUT | `init_withZero_isSoldOut` |
| 1 | IDLE | insertCoin | - | READY | `idle_insertCoin_goesReady` |
| 2 | IDLE | ejectCoin | - | IDLE | `idle_ejectCoin_isIgnored` |
| 3 | IDLE | turnCrank | - | IDLE | `idle_turnCrank_isIgnored` |
| 4 | IDLE | refill(n) | n > 0 | IDLE | `idle_refill_staysIdle` |
| 5 | READY | insertCoin | - | READY | `ready_insertCoin_isRejected` |
| 6 | READY | ejectCoin | - | IDLE | `ready_ejectCoin_goesIdle` |
| 7 | READY | turnCrank | gumballs > 1 | IDLE | `ready_turnCrankWithMany_goesIdle` |
| 8 | READY | turnCrank | gumballs == 1 | SOLD_OUT | `ready_turnCrankWithLast_goesSoldOut` |
| 9 | READY | refill(n) | n > 0 | READY | `ready_refill_staysReady` |
| 10 | SOLD_OUT | insertCoin | - | SOLD_OUT | `soldOut_insertCoin_isRejected` |
| 11 | SOLD_OUT | ejectCoin | - | SOLD_OUT | `soldOut_ejectCoin_isIgnored` |
| 12 | SOLD_OUT | turnCrank | - | SOLD_OUT | `soldOut_turnCrank_isIgnored` |
| 13 | SOLD_OUT | refill(n) | n > 0 | IDLE | `soldOut_refill_goesIdle` |

Үр дүн (`results/mvn-test-B.txt`): Tests run: 15, Failures: 1, Errors: 0, Skipped: 0.

`ready_turnCrankWithLast_goesSoldOut` тест улаан болсон: `hasCoin` assert дээр `expected: <false> but was: <true>`. Сүүлчийн бохь гарч SOLD_OUT болоход зоосны тэмдэглэгээ цэвэрлэгдэхгүй байгаа нь I3 инвариантыг зөрчиж байна.

Ногоон 14 тест нь тухайн бэлтгэл, оролт дээр эдгээр шилжилт спецификацийн дагуу ажиллаж байгааг батална. Харин бүх боломжит event-ийн дараалал, бүх бохины тоон дээр инвариант хадгалагдана гэдгийг баталж чадахгүй.

## C. Мини model checker (хязгаарлагдмал гүнтэй хайлт)

`ExplorerTest` нь гүнийг 0-ээс 5 хүртэл өсгөж, эхний бохины тоо `0, 1, 3` бүрд `insertCoin`, `ejectCoin`, `turnCrank`, `refill(2)` event-үүдийн бүх дарааллыг ажиллуулна. Дараалал бүрийн төгсгөлд I1, I2, I3 инвариантыг шалгана:

- I1: `gumballs >= 0`
- I2: `state == SOLD_OUT` бол зөвхөн `gumballs == 0` үед
- I3: `hasCoin == (state == READY)`

Үр дүн (`results/checker-bug.txt`):

| Үзүүлэлт | Утга |
|----------|------|
| Нийт шалгасан дараалал (хоосонтой) | 4095 |
| Хоосон дарааллыг тооцохгүй | 4092 |
| Зөрчилтэй дарааллын тоо | 196 |

Хамгийн богино сөрөг жишээ: эхний бохь = 1, дараалал = `[insertCoin, turnCrank]`, зөрчсөн инвариант: I3.

Тайлбар: нэг зоос хийгээд сүүлчийн бохийг гаргахад машин `SOLD_OUT` болно, гэвч `hasCoin` нь `true` хэвээр үлдэнэ. Энэ нь Хэсэг B-ийн `ready_turnCrankWithLast_goesSoldOut` тестийн алдаатай ижил шалтгаантай.

Хязгаар: хайлт зөвхөн гүн 5 хүртэл, эхний бохь 0, 1, 3, `refill(2)` нэг утгатай тул алдаа олдохгүй байсан бол ч инвариант үргэлж хадгалагдана гэж батлахгүй байсан. Харин энд сөрөг жишээ олдсон тул алдааны оршихуйг тодорхой нотолж байна.

## D1. Регресс тест (алдааг засахаас өмнө)

Хэсэг C-ийн checker-ийн олсон хамгийн богино сөрөг жишээг (эхний бохь = 1, дараалал `[insertCoin, turnCrank]`) `RegressionTest.lastGumball_clearsCoinFlag_i3` тест болгон тусад нь бичсэн. Тест нь `READY` төлөвөөс сүүлчийн бохийг гаргаад `SOLD_OUT` болсны дараа `hasCoin == false` эсэхийг шалгана (I3 инвариант).

Алдааг засахаас өмнөх үр дүн (`results/regression-fail.txt`): Tests run: 17, Failures: 3, Errors: 0, Skipped: 0.

| Тест | Үр дүн | Шалтгаан |
|------|--------|----------|
| `GumballMachineTest.ready_turnCrankWithLast_goesSoldOut` | FAIL | `hasCoin` expected false but was true |
| `ExplorerTest.invariantsHoldUpToDepth5` | FAIL | 196 дараалал I3 зөрчсөн |
| `RegressionTest.lastGumball_clearsCoinFlag_i3` | FAIL | `hasCoin` expected false but was true |
| `GumballMachineTest` бусад 14 тест | PASS | - |

Гурван уналт нь нэг л алдаанаас үүдэлтэй: сүүлчийн бохь гарч `SOLD_OUT` болоход `hasCoin` цэвэрлэгдэхгүй. Регресс тест нь энэ алдааг хамгийн жижиг, ойлгомжтой байдлаар тусгаарлаж өгснөөр засвар хийсний дараа ижил алдаа дахин гарахаас хамгаална.

## D2. Алдааны засвар

Алдаа: `GumballMachine.turnCrank()` дотор `hasCoin = false` нь зөвхөн `gumballs > 0` салаанд байсан. Сүүлчийн бохь гарах (`else`) салаанд `hasCoin` цэвэрлэгдэхгүй байсан тул `SOLD_OUT` төлөвт `hasCoin == true` болж I3 инвариант зөрчигдөж байсан.

Засвар (`src/main`-д нэг мөр нэмсэн):

```diff
         } else {
+            hasCoin = false;
             state = State.SOLD_OUT;
         }
```

Засвар хийсний дараах үр дүн (`results/fix-pass.txt`):

| Тест | Өмнө (D1) | Одоо |
|------|-----------|------|
| `GumballMachineTest` (15 тест) | 1 FAIL | 15 PASS |
| `RegressionTest.lastGumball_clearsCoinFlag_i3` | FAIL | PASS |
| `ExplorerTest.invariantsHoldUpToDepth5` | FAIL (196 зөрчил) | PASS (0 зөрчил) |
| Нийт | Tests run: 17, Failures: 3 | Tests run: 17, Failures: 0, `BUILD SUCCESS` |

Нэг засвараар гурван уналт зэрэг арилсан нь тэд бүгд нэг л шалтгаантай байсныг баталж байна. Checker гүн 5 хүртэл, эхний бохь 0, 1, 3 дээр зөрчил олсонгүй. Энэ нь тухайн хүрээнд инвариант хадгалагдаж байгааг харуулах боловч бүх боломжит дараалалд хадгалагдана гэсэн нотолгоо биш.

## Дүгнэлт

Энэ лабораторид би GumballMachine төлөвийн машиныг Mermaid диаграмаар загварчилж, шилжилт бүрд нэг тест бичсэн (15 тест). 15 тестээс 14 нь ногоон байсан ч нэг нь I3 инвариант (`hasCoin == (state == READY)`) зөрчигдсөнийг барьсан. Шилжилтийн 100% хамрал нь тухайн нэг оролт дээр шилжилт бүр спецификацийн дагуу ажиллахыг шалгадаг боловч event-ийн урт дараалал, өөр өөр бохины тоон дээр инвариант хадгалагдахыг баталдаггүй.

Мини model checker (`ExplorerTest`) гүн 5 хүртэл, эхний бохь 0, 1, 3 дээр нийт 4095 дарааллыг шалгаж, 196 дараалал инвариант зөрчсөнийг олсон. Хамгийн богино сөрөг жишээ нь `[insertCoin, turnCrank]` (эхний бохь = 1) байв. Үүнийг `RegressionTest`-д тусад нь тест болгож, засахаас өмнө улаан байхыг нь харсан (17 тест, 3 уналт). Дараа нь `turnCrank`-ийн сүүлчийн бохийн салаанд `hasCoin = false;` гэсэн нэг мөр нэмж засахад 17 тест бүгд ногоон болж, checker 0 зөрчил олсон.

Хязгаарлалт: checker зөвхөн гүн 5, эхний бохь 0/1/3, `refill(2)` гэсэн хязгаартай тул 0 зөрчил гарсан нь инвариант бүх дараалалд хадгалагдана гэсэн нотолгоо биш, зөвхөн энэ хүрээнд алдаа олдоогүй гэсэн үг юм.
