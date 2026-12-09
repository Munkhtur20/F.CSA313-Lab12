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
