# Online Store · AUT Software Design, Phase 3

[Layer design and use cases](docs/layer-design.md) · [Phase 2 source](https://github.com/sooofi2004/Software_Design_AUT/tree/fd0c40b)

[گزارش بررسی و نتایج آزمون](docs/verification-fa.md)

The Persian console store retains the 36 stories in [the traceability table](docs/traceability-fa.md), including checkout, retryable simulated payment, inventory management and buyer reviews. Order cancellation is a separate menu path within checkout. The assignment calls for continuity in the Phase 2 repository. This separate repository imports its Java baseline at fd0c40b.

## Run

Use JDK 17+ with UTF-8. From the project root on Linux or macOS run `sh run.sh`. On Windows run `run.bat`. Alternatively, with Maven installed:

```sh
mvn clean test
mvn package
java -jar target/online-store-1.0.0.jar
```

The main class is `ir.ac.store.Main`. Each run starts with two products and a demo administrator (`admin@store.test`, password `Admin123!`). All data is in memory and disappears on exit. Use fictional information. The reset notifier prints to the console and the payment gateway simulates failure on the first attempt per order.

## Packages under ir.ac.store

| Package | Responsibility |
| --- | --- |
| cli | StoreCli routes input to six menu controllers. ConsoleIo parses numbers and formats views and errors. |
| service | UserService, CartService, ProductService, OrderService, PaymentService and ReviewService enforce permissions and coordinate use cases. |
| repository | Six interfaces specify lookup, write, missing-result and failure semantics. InMemory implementations own the collections and queries. |
| model | Entities, snapshots and value objects enforce local invariants such as positive quantities and legal order transitions. |

Main supplies the clock, hasher, notifier and gateway. StoreApplication is the composition root. It constructs one repository per aggregate and injects the same instances into dependent services. The catalog reads the same reviews that ReviewService saves. The in-memory implementation assumes a single CLI thread, sequential IDs and no physical deletion of entities. Users and carts are mutable references. Calls to save make writes explicit. Cross-repository transactions are outside this implementation.

## Trace a purchase

1. Register and log in from AccountMenu. Add a shipping address and note its key.
2. Select a product in CatalogMenu, then add a quantity in CartMenu. The service derives the owner from the session and price from the catalog.
3. In OrderMenu choose 1 and enter the address key. OrderService checks availability, snapshots prices, reserves stock, saves a pending order and clears the cart.
4. Choose 2 twice with that order ID. Check both attempts with 5. Only a matching receipt with an unused reference changes the order to PAID.
5. For cancellation, create a second order and use 6 before paying. Check restored stock from the administrator account.

## Review and testing

Run `mvn test` from the root. StoreAcceptanceTest and StoreCliTest exercise the original workflows. RepositoryContractTest checks shared rankings, empty results, snapshots and isolation. A missing single result uses Optional.empty(), a list query may return an empty list, and a failed operation throws DataAccessException.

To run only the repository contract checks, use `mvn -Dtest=RepositoryContractTest test` from the project root. Run the full suite with `mvn clean test` before integration; Maven writes individual test reports to `target/surefire-reports/`.

Melika Taheri Soufi (member-1) handles layer design, repositories, service wiring, contract tests and the workbook. Paria Gharakhani (member-2) is assigned order and payment repository verification and peer review. Each feature targets its owner's personal branch. Review each personal branch before merging to develop, then promote tested develop to main.
