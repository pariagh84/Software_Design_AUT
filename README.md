# Online Store · AUT Software Design

[راهنمای فارسی](README-fa.md) · [Phase 2 design](docs/phase-two-design.pdf) · [Phase 3 layers](docs/layer-design.md) · [Phase 3 report](docs/phase-three-report.pdf) · [36 user stories](docs/traceability-fa.md)

A Persian-language Java console application for browsing products, managing a cart, placing orders, retrying simulated payments and reviewing purchases. Administrators manage products, inventory and order fulfillment.

| Author | Student number | Phase 3 work |
| --- | --- | --- |
| [Melika Taheri Soufi](https://github.com/sooofi2004) | 40113017 | Layer design, repositories, service wiring, contract tests and documentation |
| [Paria Gharakhani](https://github.com/pariagh84) | 40313429 | Order and payment tests, ID allocation and regression tests, contract corrections, report and packaging |

## Run the integrated store

Use JDK 17 or newer and UTF-8. Run commands from the repository root.

| Environment | Command |
| --- | --- |
| macOS or Linux | `sh run.sh` |
| Windows | `run.bat` |
| IntelliJ IDEA | Open `pom.xml`, select JDK 17+ and run `ir.ac.store.Main` |

The scripts compile the current source without Maven. To run the tests and build a fresh JAR with Maven, use

```sh
mvn clean verify
java -jar target/online-store-1.0.0.jar
```

To run the store without building it, use the packaged Phase 3 JAR with `java -jar dist/online-store-1.0.0.jar`.

Each launch starts with a book and a keyboard. The demo administrator uses `admin@store.test` and `Admin123!`. Use fictional data. The store keeps one session in memory, prints reset codes to the console and discards data on exit. The payment gateway never moves real money.

## What changed between phases?

| Phase | Design decisions | References |
| --- | --- | --- |
| 2 · Domain design and SOLID | Model accounts, products, orders and payments. Separate the payment gateway and password handling from business rules. Keep quantities positive and order transitions explicit. | [UML diagrams](docs/uml/) · [Domain stories](docs/domain-stories-fa.md) · [Phase 2 snapshot](https://github.com/pariagh84/Software_Design_AUT/tree/archive/phase-2) |
| 3 · Layered architecture | Preserve the same user stories while moving lookups and writes behind six repository interfaces. Share the in-memory implementations through constructor injection. | [Layer and contract tables](docs/layer-design.md) · [Report](docs/phase-three-report.pdf) · [Integration PR #19](https://github.com/pariagh84/Software_Design_AUT/pull/19) |

The integrated version retains Phase 2's input validation fix and its regression test. The [class catalog](docs/class-catalog.md) and [glossary](docs/glossary-fa.md) describe the current code. The UML diagrams and the files directly inside `evidence/` document earlier versions.

## Follow a request through the code

| Package under `ir.ac.store` | Responsibility |
| --- | --- |
| [cli](src/main/java/ir/ac/store/cli/) | `StoreCli` routes input to six menu controllers. `ConsoleIo` parses input and formats output. |
| [service](src/main/java/ir/ac/store/service/) | Account, product, cart, order, payment and review services enforce permissions and coordinate use cases. |
| [repository](src/main/java/ir/ac/store/repository/) | Six contracts define 34 methods. Missing records return an empty optional or list. A storage failure raises `DataAccessException`. |
| [model](src/main/java/ir/ac/store/model/) | Value objects and entities enforce rules such as whole-rial prices and valid order transitions. |

[Main](src/main/java/ir/ac/store/Main.java) selects the clock, password hasher, notifier and gateway. [StoreApplication](src/main/java/ir/ac/store/service/StoreApplication.java) creates and injects shared repositories. For example, the catalog reads the same reviews that the review service saves. Each nextId() lookup returns the smallest unused positive ID without reserving it. The CLI is single-threaded and writes across repositories are not transactional.

## Try a purchase

1. Open menu 1. Register, log in and add an address using options 1, 2 and 9. Note the address key.
2. In menu 3, choose option 1. Add two units of product 1. The cart total is 5,000,000 IRR.
3. In menu 4, choose option 1 and enter the address key. The order freezes the price and address, reserves two books and clears the cart. Available stock drops from eight to six.
4. In menu 4, choose option 2 twice with the same order ID. The first attempt fails and the retry succeeds. Option 5 shows both attempts. Payment does not reduce inventory again.
5. To test cancellation, create a new order and use menu 4, option 6 before paying. The reserved units return to stock exactly once.

## Tests

The [integrated test suite](src/test/java/ir/ac/store/) contains **60 test methods**.

| Scope | Methods |
| --- | ---: |
| StoreAcceptanceTest | 47 |
| StoreCliTest | 3 |
| RepositoryContractTest | 5 |
| OrderRepositoryTest | 2 |
| PaymentRepositoryTest | 2 |
| RulesTest | 1 |

Run `mvn clean test` for the whole suite. Maven writes results to `target/surefire-reports/`. The output of a complete run is in [evidence/phase-3](evidence/phase-3/maven-verify.txt). To run only the nine repository tests, use

```sh
mvn -Dtest=RepositoryContractTest,OrderRepositoryTest,PaymentRepositoryTest test
```

The [earlier verification notes](docs/verification-fa.md) cover an intermediate 54-test build. The two order tests and two payment tests brought Phase 3 to 58. Integration retained the additional Phase 2 `RulesTest`, bringing the count to 59. The 60th test checks nonconsecutive keys and repeated ID lookups across five repositories.

## Collaboration

Melika worked on layer design, repositories, service wiring, contract tests and documentation. Paria tested reservations and payments, fixed ID allocation, updated contracts and the report, and packaged the application. The original personal branch reviews are [member-1](https://github.com/sooofi2004/Software_Design_AUT_Phase3/pull/5) and [paria](https://github.com/sooofi2004/Software_Design_AUT_Phase3/pull/11). In this repository, `member-1` is Melika's personal branch and `paria` is Paria's.

Phase 3 began in a separate repository and moved here through [#19](https://github.com/pariagh84/Software_Design_AUT/pull/19). [#26](https://github.com/pariagh84/Software_Design_AUT/pull/26) merged directly from `paria` to `main`. [#21](https://github.com/pariagh84/Software_Design_AUT/pull/21), [#25](https://github.com/pariagh84/Software_Design_AUT/pull/25) and [#28](https://github.com/pariagh84/Software_Design_AUT/pull/28) have no recorded approval from the other member. Correcting the authorship of five commits changed historical commit IDs.

The required path is a feature PR to the author's personal branch, a PR to `develop` approved by the other member, then a release PR to `main`.
