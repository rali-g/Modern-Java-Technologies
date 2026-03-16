# Modern Java Technologies

Coursework repository for the **Modern Java Technologies** elective at Sofia University (FMI).  
This course took me from core Java fundamentals all the way to building a production-style networked application from scratch.

---

## SplitWise — Final Project

The centrepiece of this repo. A fully functional **SplitWise clone** — a multi-user expense-splitting application with a client-server architecture, built entirely in Java 17.

### What it does
- **Register, login & logout** with secure password hashing (random salts + SHA)
- **Add friends** and **create groups** (3+ members) to track shared expenses
- **Split expenses** between friends or across a group, with automatic debt balancing
- **Record payments** and view outstanding balances via `get-status`
- **Offline notifications** so users learn about new debts the next time they log in

### Architecture & design decisions

The project is structured as a **multi-module Maven build** (`SplitWiseServer` + `SplitWiseClient`).

| Layer | Details |
|---|---|
| **Networking** | Non-blocking I/O with Java NIO — `Selector`, `ServerSocketChannel` and `SocketChannel` handle many concurrent clients on a single thread |
| **Concurrency** | `ConcurrentHashMap` for session tracking; `synchronized` blocks around shared debt records to prevent race conditions |
| **Persistence** | CSV-based storage coordinated through an `AbstractCsvPersister` hierarchy, with a JVM **shutdown hook** that flushes all data on exit — even on unexpected termination |
| **Security** | Passwords are never stored in plain text — each user gets a random salt and a hashed password |
| **Command handling** | The Command pattern (`CommandCreator` → `Command` → `CommandExecutor`) cleanly maps every client message to a service call, making it trivial to add new commands |
| **Domain model** | `Relation` → `Friendship` / `Group`; debts tracked via `DebtRecord` with a `Pair<User,User>` key, supporting bidirectional lookups and automatic netting |
| **Testing** | JUnit 5 & Mockito — unit tests for services, command parsing, debt calculations, friendship & group managers |

### What I learnt building this

This project forced me to pull together almost everything from the course into a single codebase:

- **Java NIO** — writing a non-blocking server that multiplexes many clients over a single selector loop
- **Thread safety** — understanding when `ConcurrentHashMap` is enough and when you still need `synchronized`
- **Clean architecture** — separating networking, command parsing, business logic and persistence into distinct packages so each can be tested in isolation
- **Defensive programming** — a custom exception hierarchy (`UserNotFoundException`, `GroupAlreadyExistsException`, `InvalidRelationSizeException`, …) that gives callers meaningful error messages instead of cryptic stack traces
- **Data persistence** — designing a CSV-based storage layer with an abstract persister base class and a shutdown hook to guarantee data safety

---

## Homeworks


| # | Topic | What I practised |
|---|---|---|
| **1** | **Job Match Platform** | OOP modelling with interfaces, abstract classes and enums; similarity-based matching algorithms; custom exception hierarchies |
| **2** | **Space Mission Scanner** | The Stream API on real CSV datasets; implementing the Rijndael (AES) block cipher from scratch; Java records |
| **3** | **News Feed Client** | Java's `HttpClient` against a live REST API; JSON deserialization with Gson; builder-pattern URL construction; mocking external calls with Mockito |

---

## Weekly Labs


| Lab | Focus |
|---|---|
| 1 | Java fundamentals — arrays, strings, algorithms |
| 2 | OOP — interfaces, inheritance, polymorphism |
| 3 | Abstract classes, comparators, exception handling |
| 4 | Collections, generics, filtering & sorting |
| 5 | Event bus — publish/subscribe pattern with generics |
| 6 | Pipelines, caching, I/O & file operations |
| 7 | Image processing — grayscale conversion, Sobel edge detection |
| 8 | Stream API — order analysis from CSV data |
| 9 | Multithreading — producer/consumer threads, steganography |
| 10 | Client-server networking — music streaming with Java NIO |

