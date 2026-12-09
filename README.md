B-ийн тэмдэглэл: 16 тест ногоон тул 13 шилжилт бүр спецификацийн дагуу төлөв, буцаах утга, gumballs, dispensed-ийн хувьд зөв ажиллав. Харин hasCoin талбарыг ямар ч тест шалгаагүй, мөн олон event дараалан орох үеийн инвариантуудыг шалгаагүй тул алдаа «харагдахгүй» байв.
C-ийн шинжилгээ: хамгийн богино сөрөг жишээ initial=1 [insertCoin, turnCrank], I3 зөрчигдсөн. B-ийн ready_turnCrank_lastGumball_goesToSoldOut нь яг энэ дарааллыг ажиллуулдаг ч зөвхөн state, gumballs, dispensed-ийг assert хийдэг, hasCoin-ийг шалгадаггүй тул алдсан.
D-ийн дүгнэлт: «гүн 5-д зөрчилгүй» нь алдаагүй гэсэн баталгаа биш. Зөвхөн тодорхой event багц, эхний бохь 0/1/3, гүн ≤5 хүрээнд шалгасан. Гүнзгий дараалал, өөр утга (жишээ нь refill(100)) шалгагдаагүй.
Дүгнэлт (6–8 өгүүлбэр): загвараас тест гаргах нь шилжилт бүр өөрийн спецификацийн дагуу ажилладгийг өгсөн, инвариант шалгах нь бүх богино дарааллын дундаас нууц алдааг олсон. TLA+ шиг багаж хайлтын орон зайг (state space) гүн, event, утгаараа том болгож, инвариантыг хэлбэржсэн байдлаар баталдаг.16 тест бүгд ногоон тул 13 шилжилт бүр нэг удаа спецификацийн дагуу төлөв, буцаах утга, үлдэгдэл/dispensed-ийн хувьд ажиллаж байгааг батлав. Харин хэдэн event дараалан орох үеийн төлөвийн нийцлийг, мөн I1–I3 инвариантуудыг (жишээ нь hasCoin талбар) шалгаагүй тул алдаа «харагдахгүй» байх боломжтой.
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

