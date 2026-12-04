# Online Store — Software Design Project

A console-based online store developed as a software design course project. The application demonstrates core e-commerce workflows, object-oriented design, business rules, and automated testing.

## Project Overview

The project includes:
- 36 user stories
- 51 main Java source files
- 50 automated tests
- In-memory data storage

All application data is stored in memory and is lost when the program terminates.

## Team Members

- Paria Gharakhani - Github: @pariagh84
- Melika Taheri Soufi - Github: @sooofi2004

## Requirements

- Java Development Kit (JDK) 17 or later
- Apache Maven
- UTF-8 support

## Getting Started

### Open in IntelliJ IDEA

1. Open the project directory or select its `pom.xml` file.
2. Import the project as a Maven project.
3. Set the Project SDK to JDK 17 or later.
4. Run the `Online Store` configuration or execute `ir.ac.store.Main.main()`.

### Build and Test

Run the following command from the project root:

```bash
mvn clean verify
```

To run the generated JAR:

```bash
java -jar target/online-store-1.0.0.jar
```

The first Maven build requires an internet connection to download build plugins and JUnit. The application itself has no external runtime dependencies.

### Run Without Maven

On macOS or Linux, run:

```bash
./run.sh
```

On Windows, run:

```bash
run.bat
```

Both scripts require JDK 17 or later.

To run the packaged JAR included in the distribution directory:

```bash
java -jar dist/online-store-1.0.0.jar
```

## Demo Data

A sample administrator account is provided:

- Email: `admin@store.test`
- Password: `Admin123!`

Customers can register through the account menu and then log in. Public registration does not create administrator accounts.

Sample products:

| Product | Price | Initial Stock |
|---|---:|---:|
| Book | 2,500,000 IRR | 8 |
| Keyboard | 4,800,000 IRR | 5 |

## Application Menus

1. **Account:** Registration, login, logout, password recovery, profile management, and address management.
2. **Products:** Product listings, details, search, filtering, sorting, and categories.
3. **Shopping Cart:** Add items, view the cart, update quantities, remove items, clear the cart, and preview checkout.
4. **Orders and Payments:** Select an address, place orders, make payments, view order history and details, review payment attempts, and cancel unpaid orders.
5. **Reviews:** Submit written reviews and ratings, and view public reviews.
6. **Administration:** Manage inventory and stock history, create/edit/deactivate products, and manage orders.
7. **Exit:** Terminate the application.

## Important Business Rules

- All monetary values are represented as integer amounts in Iranian rials (IRR).
- Shipping fees, taxes, and discounts are zero in this version and are outside the required user stories.
- The shopping cart uses current product prices.
- An order preserves the product names, prices, and delivery address as they were when the order was placed.
- Placing an order reserves the available stock. Successful payment does not deduct the stock a second time.
- Failed payments can be retried.
- Cancelling an order that is awaiting payment releases its reserved stock.
- Stock reservations do not expire automatically.
- "Most popular" refers to the highest number of review records submitted by customers who purchased the product.
- "Highest rated" refers to the highest average review score.

## Explicit Simulations and Limitations

- The payment gateway is simulated locally: the first payment attempt for each order fails, and the second succeeds. No real bank connection or money transfer takes place.
- Password recovery codes are displayed in the console. No real email or SMS messages are sent.
- Recovery codes expire after ten minutes and can only be used once.
- The demonstration administrator account and local communication mechanisms are not suitable for production use.
- Password input may be visible when running the application through an IDE console. In a real terminal, `Console.readPassword` is used when available.
- The application is single-threaded and supports a single session.
- Closing the application deletes all in-memory data.

## Documentation and Evidence

- `docs/glossary-fa.md` — Standardized names and responsibilities of project types.
- `docs/traceability-fa.md` — Mapping of the 36 user stories to methods and menu flows.
- `docs/class-catalog.md` — Catalog of members extracted from compiled classes.
- `docs/domain-model.mmd` — Domain relationships and multiplicities.
- `evidence/` — Build reports, JUnit results, shopping workflow input/output, and an IntelliJ screenshot.

## Code Conventions

- Package names use lowercase letters.
- Class names use `UpperCamelCase`.
- Methods and variables use `lowerCamelCase`.
- Constants use `UPPER_SNAKE_CASE`.
- Indentation uses four spaces.
- Braces follow the K&R style.
- Imports are explicit.
- Methods are kept focused, with separate responsibilities for displaying information and validating payment receipts.
