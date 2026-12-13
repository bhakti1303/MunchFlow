# MunchFlow

A console food-delivery application written in plain Java with a MySQL database.
Customers register, log in, browse restaurants and menus, fill a cart, place orders
and track them while a background thread moves each order through its stages.

**Focus of the project:** Java OOP, JDBC + MySQL (DAO pattern), multithreading,
collections, exception handling, streams/lambdas and file handling.

## Features

| Area | What it does |
|------|--------------|
| Accounts | Register / login (passwords stored as SHA-256 hashes) |
| Browse | List restaurants and menus, **sort** restaurants by rating or name and menu items by price (`Comparable` / `Comparator`) |
| Cart | Items stored in a `LinkedHashMap` keyed by food id; add, merge quantities, **remove item**; one restaurant per cart |
| Validation | Own exceptions: `InvalidEmailException`, `WeakPasswordException`, `InvalidQuantityException` (email needs `@` + domain, password >= 6 characters, quantity 1 to 20 per item) |
| Orders | Order saved in a database transaction (`orders` + `order_items`) |
| Multithreading | `OrderProcessor` (a `Runnable` in a 5-thread `ExecutorService`) moves each order `PLACED -> PREPARING -> OUT_FOR_DELIVERY -> DELIVERED`; a lock makes sure two orders never get the same delivery partner |
| Reports | Streams + lambdas: top 3 rated restaurants, vegetarian dishes by price, unique cuisines, total spending |
| Receipts | Saved as `receipts/receipt_order_<id>.txt` (automatically after ordering, or later from the menu) |

## Project structure

```
MunchFlow/                  <- repository root
├── README.md
└── MunchFlow/              <- project folder (run all commands from here)
    ├── Main.java           console menu
    ├── model/              Restaurant, FoodItem, Cart, CartItem, Order, User, DeliveryPartner
    ├── dao/                UserDAO, RestaurantDAO, FoodItemDAO, OrderDAO, DeliveryPartnerDAO (JDBC)
    ├── thread/             OrderProcessor (background order processing)
    ├── service/            ReportService (streams and lambdas)
    ├── exception/          custom exceptions
    ├── util/               DBConnection, InputUtil, PasswordUtil, ValidationUtil, ReceiptWriter
    ├── database/schema.sql tables + sample data
    └── lib/                MySQL Connector/J (JDBC driver)
```

## Requirements

* JDK 17 or newer (JDK 21 was used for testing; the code needs at least Java 14 for `switch` arrows)
* MySQL 8 (MariaDB 10.x also works)

## Setup

1. **Create the database.** From the project folder:
   ```
   mysql -u root -p < database/schema.sql
   ```
   This creates `munchflow_db`, all tables and some sample restaurants, dishes and delivery partners.
   It can be run again safely.

2. **Set your database login as environment variables.** The password is never stored in the code
   (so it never goes to GitHub).

   Linux / macOS:
   ```
   export DB_USER=root
   export DB_PASSWORD=your_mysql_password
   ```
   Windows (Command Prompt):
   ```
   set DB_USER=root
   set DB_PASSWORD=your_mysql_password
   ```
   Windows (PowerShell):
   ```
   $env:DB_USER="root"
   $env:DB_PASSWORD="your_mysql_password"
   ```

3. **Compile** (from the inner `MunchFlow` project folder):

   Linux / macOS:
   ```
   javac -encoding UTF-8 -cp "lib/*" -d out Main.java dao/*.java model/*.java util/*.java thread/*.java service/*.java exception/*.java
   ```
   Windows:
   ```
   javac -encoding UTF-8 -cp "lib/*" -d out Main.java dao\*.java model\*.java util\*.java thread\*.java service\*.java exception\*.java
   ```

4. **Run:**

   Linux / macOS:
   ```
   java -cp "out:lib/*" Main
   ```
   Windows:
   ```
   java -cp "out;lib/*" Main
   ```
   (If emojis look broken on Windows, run `chcp 65001` first.)

## Using the app

After login the main menu is:

```
1. View restaurants            (asks how to sort)
2. View a restaurant's menu    (asks how to sort)
3. Add item to cart
4. View cart
5. Remove item from cart
6. Place order                 (saves a receipt, starts the background thread)
7. My orders                   (status changes live: PLACED -> ... -> DELIVERED)
8. Reports
9. Save receipt of an order
10. Logout
```

An order takes about 23 seconds to be delivered (5 s until preparing starts, 8 s of preparing,
10 s delivery). When you choose Exit, the program waits until running orders finish.

## Notes

* `out/` (compiled classes) and `receipts/` (generated receipts) are ignored by Git.
* `lib/mysql-connector-j-*.jar` is committed on purpose so the project runs without Maven or Gradle.
