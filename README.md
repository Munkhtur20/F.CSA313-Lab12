# Lab 12: Загварт суурилсан тест ба мини model checker

Нэр: Munkhtur Tsogtsaikhan
Оюутны код: B242270800

```
openjdk version "26" 2026-03-17
OpenJDK Runtime Environment Temurin-26+35 (build 26+35)
OpenJDK 64-Bit Server VM Temurin-26+35 (build 26+35, mixed mode, sharing)
WARNING: A restricted method in java.lang.System has been called
WARNING: java.lang.System::load has been called by org.fusesource.jansi.internal.JansiLoader in an unnamed module (file:/Users/imac/apache-maven-3.9.6/lib/jansi-2.4.0.jar)
WARNING: Use --enable-native-access=ALL-UNNAMED to avoid a warning for callers in this module
WARNING: Restricted methods will be blocked in a future release unless native access is enabled

Apache Maven 3.9.6 (bc0240f3c744dd6b6ec2920b3cd08dcc295161ae)
Maven home: /Users/imac/apache-maven-3.9.6
Java version: 26, vendor: Eclipse Adoptium, runtime: /Library/Java/JavaVirtualMachines/temurin-26.jdk/Contents/Home
Default locale: en_MN, platform encoding: UTF-8
OS name: "mac os x", version: "26.6", arch: "aarch64", family: "mac"
```

## A: FSM (Mermaid)

```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]
    IDLE --> READY : insertCoin / hasCoin=true (true)
    IDLE --> IDLE : ejectCoin / ignore (false)
    IDLE --> IDLE : turnCrank / ignore (false)
    IDLE --> IDLE : refill(n>0) / gumballs+=n (true)
    READY --> READY : insertCoin / ignore (false)
    READY --> IDLE : ejectCoin / hasCoin=false (true)
    READY --> IDLE : turnCrank [gumballs > 1] / бохь гаргана (true)
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / бохь гаргана (true)
    READY --> READY : refill(n>0) / gumballs+=n (true)
    SOLD_OUT --> SOLD_OUT : insertCoin / ignore (false)
    SOLD_OUT --> SOLD_OUT : ejectCoin / ignore (false)
    SOLD_OUT --> SOLD_OUT : turnCrank / ignore (false)
    SOLD_OUT --> IDLE : refill(n>0) / gumballs+=n (true)
```

Шилжилт 13 (IDLE 4, READY 5, SOLD_OUT 4) + эхлэл 2. refill(n <= 0) нь false буцааж төлөв өөрчлөхгүй.

## B: Шилжилтийн хүснэгт ба тестүүд

| № | Эх төлөв | Event | Guard | Очих төлөв | Тестийн нэр |
|---|---|---|---|---|---|
| S1 | [*] | new GumballMachine(n) | n > 0 | IDLE | init_positiveGumballs_goesToIdle |
| S2 | [*] | new GumballMachine(n) | n == 0 | SOLD_OUT | init_zeroGumballs_goesToSoldOut |
| 1 | IDLE | insertCoin | - | READY | idle_insertCoin_goesToReady |
| 2 | IDLE | ejectCoin | - | IDLE | idle_ejectCoin_ignoredStaysIdle |
| 3 | IDLE | turnCrank | - | IDLE | idle_turnCrank_ignoredStaysIdle |
| 4 | IDLE | refill(n>0) | - | IDLE | idle_refillPositive_addsAndStaysIdle |
| 5 | READY | insertCoin | - | READY | ready_insertCoin_ignoredStaysReady |
| 6 | READY | ejectCoin | - | IDLE | ready_ejectCoin_goesToIdle |
| 7 | READY | turnCrank | gumballs > 1 | IDLE | ready_turnCrank_gumballsGreaterThanOne_goesToIdle |
| 8 | READY | turnCrank | gumballs == 1 | SOLD_OUT | ready_turnCrank_lastGumball_goesToSoldOut |
| 9 | READY | refill(n>0) | - | READY | ready_refillPositive_addsAndStaysReady |
| 10 | SOLD_OUT | insertCoin | - | SOLD_OUT | soldOut_insertCoin_ignoredStaysSoldOut |
| 11 | SOLD_OUT | ejectCoin | - | SOLD_OUT | soldOut_ejectCoin_ignoredStaysSoldOut |
| 12 | SOLD_OUT | turnCrank | - | SOLD_OUT | soldOut_turnCrank_ignoredStaysSoldOut |
| 13 | SOLD_OUT | refill(n>0) | - | IDLE | soldOut_refillPositive_goesToIdle |
| - | дурын | refill(n<=0) | n <= 0 | өөрчлөлтгүй (false) | anyState_refillNonPositive_rejectedNoChange |

mvn clean test үр дүн (results/mvn-test-B.txt): Tests run: 16, Failures: 0, Errors: 0, BUILD SUCCESS.

Тэмдэглэл (B): 16 тест бүгд ногоон тул 13 шилжилт бүр (болон 2 эхлэл) спецификацийн дагуу төлөв, буцаах утга, үлдэгдэл бохь, dispensed-ийн хувьд зөв ажиллаж байгааг баталлаа. Харин тестүүд нэг event-ийг тусад нь шалгадаг тул хэд хэдэн event дараалан орсны дараах төлөвийн нийцлийг, мөн I1-I3 инвариантуудыг (тухайлбал hasCoin талбарыг) шалгаагүй. Иймээс энэ шатанд суулгасан нууц алдаа ногоон тестийн ард нуугдаж байх боломжтой.

## C: Мини bounded model checker

ExplorerTest.java: events = insertCoin, ejectCoin, turnCrank, refill(2); гүн 0-5 (iterative deepening); эхний бохь 0, 1, 3; инвариант I1-I3.
Гаралт (results/checker-bug.txt):

```
Total executions checked (incl. empty): 4095
Total executions checked (non-empty):   4092
Violating sequences: 196
Shortest counterexample: initial=1 sequence=[insertCoin, turnCrank] (depth 2) violated=I3 state=SOLD_OUT hasCoin=true gumballs=0
```

Хамгийн богино сөрөг жишээ: эхний бохь 1, дараалал [insertCoin, turnCrank], I3 зөрчигдсөн.

Шинжилгээ (C): Хамгийн богино сөрөг жишээ нь эхний бохь 1 үед insertCoin, дараа нь turnCrank хийхэд төлөв SOLD_OUT болсон ч hasCoin нь true хэвээр үлдэж, I3 (hasCoin == true <=> state == READY) зөрчигддөг. B-ийн ready_turnCrank_lastGumball_goesToSoldOut тест яг энэ дарааллыг ажиллуулдаг ч зөвхөн буцаах утга, state, gumballs, dispensed-ийг assert хийдэг, hasCoin-ийг шалгадаггүй тул алдааг барьж чадаагүй. Харин checker нь бүх шилжилтийн дараа инвариантыг автоматаар шалгадаг тул 196 зөрчилтэй дарааллыг олж, хамгийн богинод нь (гүн 2) эхний сөрөг жишээг гаргасан.

## D: Засвар ба дахин баталгаажуулалт

Засварын diff (src/main):

```diff
diff --git a/src/main/java/mn/edu/must/sqat/GumballMachine.java b/src/main/java/mn/edu/must/sqat/GumballMachine.java
index f43ac6d..40b9a17 100644
--- a/src/main/java/mn/edu/must/sqat/GumballMachine.java
+++ b/src/main/java/mn/edu/must/sqat/GumballMachine.java
@@ -64,6 +64,7 @@ public class GumballMachine {
             hasCoin = false;
             state = State.IDLE;
         } else {
+            hasCoin = false;
             state = State.SOLD_OUT;
         }
         return true;
```


Засвар: turnCrank() дотор бохь дуусах (else) салбарт hasCoin = false нэмсэн. Өмнө нь hasCoin зөвхөн gumballs > 0 салбарт арилдаг байсан.

Регресс тест: sequence-ийг (эхний бохь 1, insertCoin, turnCrank) regression_insertCoinThenTurnCrankOnLastGumball_clearsCoin тест болгон нэмсэн. Засварын өмнө энэ тест улаан (Tests run: 17, Failures: 1, results/mvn-test-regression-red.txt), засварын дараа бүх тест ногоон (Tests run: 18, Failures: 0, results/mvn-test-final.txt). Checker дахин ажиллуулахад нийт 4095 гүйцэтгэл шалгагдаж зөрчил 0 болсон (results/checker-clean.txt).

Баталгаа мөн үү: Гүн 5 хүртэл зөрчилгүй гэдэг нь алдаагүй гэсэн баталгаа биш. Checker нь зөвхөн 4 event (refill нь зөвхөн 2), эхний бохь 0/1/3, гүн 5 хүртэлх дарааллыг шалгасан. Илүү урт дараалал, өөр утга (жишээ нь refill(100)) эсвэл өөр event дээр зөвхөн гарсан алдаа энэ хүрээнд харагдахгүй. Тиймээс энэ нь хязгаарлагдмал гүнтэй шалгалт, бүрэн баталгаа биш.

## Дүгнэлт

Загвараас (FSM) тест гаргах нь шилжилт бүрийг спецификацийн дагуу тусад нь шалгаж, хамралтыг 100% болгосон. Гэвч тест бүр нэг шилжилтийг л шалгадаг тул шилжилтүүдийн хоорондох нууц алдаа ногоон хэвээр үлдсэн. Инвариант шалгах (bounded checker) нь бүх богино дарааллыг автоматаар туулж, I3 зөрчлийг алдаагүйгээр олсон бөгөөд хамгийн богино сөрөг жишээг өгсөн. Энэ нь тестийн хамралт ба баталгаажуулалтын ялгааг харуулсан. Тест нь бидний бодсон тохиолдлыг шалгадаг бол checker нь бидний бодоогүй дарааллыг ч шалгадаг. Гэхдээ checker-ийн үр дүн нь гүн, event, утгын хүрээгээр хязгаарлагдмал. TLA+ шиг багаж нь системийг код бичихээс өмнө хэлбэржсэн загвараар дүрсэлж, TLC-ээр үүнээс хамаагүй том төлөвийн орон зайг хайж, инвариантыг (мөн цаг хугацааны шинж чанарыг) илүү найдвартай шалгадаг. Иймээс энэ лабын checker хэсгийг (хайлтын орон зай, инвариант) TLA+ том болгодог.
