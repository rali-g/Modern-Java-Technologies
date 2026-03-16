# Persistence Package - Complete Guide

## 📋 Table of Contents
1. [Overview](#overview)
2. [Architecture](#architecture)
3. [Core Concepts](#core-concepts)
4. [Class Breakdown](#class-breakdown)
5. [How It Works](#how-it-works)
6. [Data Flow](#data-flow)
7. [Examples](#examples)

---

## 🎯 Overview

The **persistence package** is responsible for **saving and loading** all SplitWise data to/from CSV files. Think of it as a "save game" system - when the server shuts down, all data is stored in CSV files, and when it starts up again, all the data is restored.

### What data does it save?
- **Users** (usernames, encrypted passwords)
- **Friendships** (who is friends with whom, and debts between friends)
- **Groups** (group members and debts within groups)
- **Notifications** (pending notifications for users)

---

## 🏗️ Architecture

The package uses a **hierarchical design pattern**:

```
                    DataPersistence (Coordinator)
                            |
        ┌───────────────────┼───────────────────┬──────────────┐
        |                   |                   |              |
   UserPersister    FriendshipPersister   GroupPersister  NotificationPersister
        |                   |                   |              |
        └───────────────────┴───────────────────┴──────────────┘
                            |
                  AbstractCsvPersister (Base Logic)
                            |
                    CsvPersister (Interface)
```

---

## 💡 Core Concepts

### 1. **Atomic Writes** 
**Problem**: If the server crashes while writing a file, the data might be corrupted.

**Solution**: Write to a temporary file first, then atomically move it to replace the original.

```
Step 1: Write to users.csv.tmp
Step 2: If successful, rename users.csv.tmp → users.csv (atomic operation)
```

This ensures data is **never corrupted** - it's either the old complete data or the new complete data.

### 2. **CSV Escaping**
**Problem**: What if a username contains a comma (`,`) or quote (`"`)?

**Solution**: Escape special characters by wrapping them in quotes.

```
Normal: john,password123
Special: "john,smith","pass""word"  (comma and quote escaped)
```

### 3. **Data Containers**
**Problem**: Friendships and groups need access to both user data and relationship data.

**Solution**: Use container classes (`FriendshipData`, `GroupData`) that bundle related data together.

---

## 📦 Class Breakdown

### 1. **CsvPersister** (Interface)
```java
public interface CsvPersister<T> {
    void save(T data) throws IOException;  // Save data to CSV
    void load(T data) throws IOException;  // Load data from CSV
}
```

**What it does**: Defines the contract - any persister must implement save and load methods.

**Generic Type T**: The type of data being saved/loaded (e.g., `Map<String, User>`)

---

### 2. **AbstractCsvPersister** (Abstract Base Class)

**What it does**: Provides **common functionality** for all CSV persisters.

#### Key Methods:

##### `save(T data)`
```java
public final void save(T data) throws IOException {
    Path tempPath = getTempPath();        // Get temp file path
    writeToTempFile(data, tempPath);      // Write to temp file
    atomicMove(tempPath, filePath);       // Atomic move to final location
}
```
**Logic**: 
1. Create temporary file (e.g., `users.csv.tmp`)
2. Write all data to temp file
3. Atomically replace original file with temp file
4. **Result**: Either complete success or no changes (no corruption)

##### `load(T data)`
```java
public final void load(T data) throws IOException {
    if (!Files.exists(filePath)) {
        return;  // No file = fresh start (no error)
    }
    loadFromFile(data, filePath);  // Read and parse the file
}
```
**Logic**: If the file doesn't exist, that's okay (first time running). Otherwise, load it.

##### `escapeCsv(String value)`
```java
protected String escapeCsv(String value) {
    if (needsEscaping(value)) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
    return value;
}
```
**Example**:
- Input: `Hello, World`
- Output: `"Hello, World"`
- Input: `Say "Hi"`
- Output: `"Say ""Hi"""`

##### `unescapeCsv(String value)`
```java
protected String unescapeCsv(String value) {
    if (isQuoted(value)) {
        return removeQuotesAndUnescape(value);
    }
    return value;
}
```
**Example**:
- Input: `"Hello, World"`
- Output: `Hello, World`
- Input: `"Say ""Hi"""`
- Output: `Say "Hi"`

---

### 3. **UserPersister**

**What it saves**: User accounts (usernames and encrypted passwords)

#### CSV Format:
```csv
username,passwordHash,salt
john,SGVsbG8gV29ybGQ=,U2FsdHlTYWx0
alice,QmFzZTY0RGF0YQ==,U2FsdDEyMzQ=
```

#### Key Methods:

##### `writeData(Map<String, User> users, BufferedWriter writer)`
```java
for (User user : users.values()) {
    String passwordHashB64 = Base64.encode(user.passwordHash());
    String saltB64 = Base64.encode(user.salt());
    writer.write(username + "," + passwordHashB64 + "," + saltB64);
}
```
**Logic**: 
1. Loop through all users
2. Encode password hash and salt to Base64 (binary data → text)
3. Write as CSV row

##### `loadFromFile(Map<String, User> users, Path path)`
```java
reader.readLine();  // Skip header
while ((line = reader.readLine()) != null) {
    String[] parts = line.split(",", 3);  // Split into 3 parts max
    User user = new User(
        parts[0],                         // username
        Base64.decode(parts[1]),          // passwordHash
        Base64.decode(parts[2])           // salt
    );
    users.put(user.name(), user);
}
```
**Logic**:
1. Skip the header row
2. Read each line
3. Split by comma (max 3 parts to handle escaped commas)
4. Decode Base64 data back to bytes
5. Create User object and add to map

---

### 4. **FriendshipPersister**

**What it saves**: Friend relationships and debts between friends

#### CSV Format:
```csv
user1,user2,debtor,creditor,amount
john,alice,john,alice,25.50
bob,charlie,,,
```

- Row 1: John owes Alice $25.50
- Row 2: Bob and Charlie are friends but no debt

#### Key Concepts:

##### Why track processed pairs?
```java
Set<Pair<String, String>> processedPairs = new HashSet<>();
```
**Problem**: If John is friends with Alice, we don't want to save both (John, Alice) and (Alice, John).

**Solution**: Use a sorted pair to ensure we only process each friendship once.

##### `writeData(FriendshipData data, BufferedWriter writer)`
```java
for (User user : data.getUsers().values()) {
    for (User friend : friendshipManager.getFriends(user)) {
        Pair pair = Pair.sorted(user.name(), friend.name());
        if (!processedPairs.contains(pair)) {
            processedPairs.add(pair);
            // Write friendship with debt info
        }
    }
}
```
**Logic**:
1. For each user, get their friends
2. For each friend, create a sorted pair (alphabetically)
3. If not already processed, write the friendship
4. This ensures each friendship is written exactly once

##### Writing debts:
```java
double debt = friendship.getDebt(friend, user);
if (Math.abs(debt) > 0.00001) {  // Ignore tiny amounts
    String debtor = debt > 0 ? friend.name() : user.name();
    String creditor = debt > 0 ? user.name() : friend.name();
    writer.write(user + "," + friend + "," + debtor + "," + creditor + "," + amount);
}
```
**Logic**: 
- `getDebt(friend, user)` returns positive if user owes friend
- Determine debtor/creditor based on sign
- Only save if debt is significant (> $0.00001)

##### `loadFromFile(FriendshipData data, Path path)`
```java
while ((line = reader.readLine()) != null) {
    String[] parts = line.split(",", 5);
    User user1 = users.get(parts[0]);
    User user2 = users.get(parts[1]);
    
    friendshipManager.addFriendship(user1, user2);  // Create friendship
    
    if (parts[2] and parts[3] and parts[4] are not empty) {
        User debtor = users.get(parts[2]);
        User creditor = users.get(parts[3]);
        double amount = Double.parse(parts[4]);
        friendship.addDebt(debtor, creditor, amount);  // Add debt
    }
}
```
**Logic**:
1. Parse user1 and user2, create friendship
2. If debt data exists (columns 3-5), parse and add debt
3. Otherwise, just the friendship (no debt)

---

### 5. **GroupPersister**

**What it saves**: Groups and debts within groups

#### CSV Format:
```csv
groupName,members,debtor,creditor,amount
Roommates,john;alice;bob,john,alice,50.00
Roommates,john;alice;bob,john,bob,30.00
Roommates,john;alice;bob,alice,bob,20.00
Vacation,alice;charlie;dave,,,
```

- Multiple rows per group (one per debt)
- Members separated by semicolons (`;`)
- Last row: Group with no debts yet

#### Key Concepts:

##### Why multiple rows per group?
**Problem**: A group can have many debts (John owes Alice, John owes Bob, Alice owes Bob, etc.)

**Solution**: One row per debt, but all rows have the same member list.

##### `buildMemberList(Group group)`
```java
StringBuilder members = new StringBuilder();
for (User member : group.getUsers()) {
    if (!members.isEmpty()) {
        members.append(";");
    }
    members.append(member.name());
}
return members.toString();  // "john;alice;bob"
```
**Logic**: Join all member names with semicolons.

##### `writeGroupRows(Group group, BufferedWriter writer)`
```java
String members = buildMemberList(group);  // "john;alice;bob"
boolean hasDebts = false;

for (User debtor : group.getUsers()) {
    for (User creditor : group.getUsers()) {
        if (!debtor.equals(creditor)) {
            double debt = group.getDebt(debtor, creditor);
            if (debt > THRESHOLD) {
                writer.write(groupName + "," + members + "," + 
                           debtor + "," + creditor + "," + debt);
                hasDebts = true;
            }
        }
    }
}

if (!hasDebts) {
    writer.write(groupName + "," + members + ",,,");  // No debt row
}
```
**Logic**:
1. Build member list once
2. For each pair of members, check if debt exists
3. Write a row for each significant debt
4. If no debts at all, write one row with empty debt columns

##### `loadFromFile(GroupData data, Path path)`
```java
Map<String, Group> loadedGroups = new HashMap<>();

while ((line = reader.readLine()) != null) {
    String[] parts = line.split(",", 5);
    String groupName = parts[0];
    
    Group group = loadedGroups.get(groupName);
    if (group == null) {
        // Parse members: "john;alice;bob" → Set<User>
        String[] memberNames = parts[1].split(";");
        Set<User> members = new HashSet<>();
        for (String name : memberNames) {
            members.add(users.get(name));
        }
        
        // Create group
        group = new Group(members, new DebtRecord(), groupName);
        groupManager.addGroup(group);
        loadedGroups.put(groupName, group);
    }
    
    // Load debt if exists
    if (parts[2] and parts[3] and parts[4] not empty) {
        User debtor = users.get(parts[2]);
        User creditor = users.get(parts[3]);
        double amount = Double.parse(parts[4]);
        group.addDebt(debtor, creditor, amount);
    }
}
```
**Logic**:
1. Track loaded groups in a map
2. For each row:
   - If group not loaded yet, parse members and create it
   - If group already loaded, just get it from map
   - Load debt if present
3. This handles multiple rows per group correctly

---

### 6. **NotificationPersister**

**What it saves**: Pending notifications for users

#### CSV Format:
```csv
username,notification
john,"Alice paid you $25.50"
bob,"You have been added to group Roommates"
alice,"Welcome to SplitWise!"
```

#### Key Challenge: Multiline Notifications

**Problem**: Notifications can contain newlines!
```
john,"Alice paid you.
This is a multiline
notification."
```

##### `readQuotedField(BufferedReader reader, String initialPart)`
```java
StringBuilder field = new StringBuilder(initialPart);

while (!isQuotedFieldComplete(field.toString())) {
    String line = reader.readLine();
    field.append("\n").append(line);
}

return field.toString();
```
**Logic**:
1. Start with first line
2. Keep reading lines until we find the closing quote
3. Append all lines with newlines

##### `isQuotedFieldComplete(String field)`
```java
if (!field.endsWith("\"")) {
    return false;
}

// Count trailing quotes
int quoteCount = 0;
for (int i = field.length() - 1; i >= 0 && field.charAt(i) == '"'; i--) {
    quoteCount++;
}

return quoteCount % 2 == 1;  // Odd number = closing quote
```
**Why this logic?**
- `"Hello"` - 1 quote at end → complete ✓
- `"Say ""Hi"""` - 3 quotes at end → complete ✓ (escaped quote + closing)
- `"Say ""Hi""` - 2 quotes at end → incomplete ✗ (just escaped quote)

---

### 7. **DataPersistence** (Coordinator)

**What it does**: Orchestrates all persisters and provides a simple API.

#### Constructor:
```java
public DataPersistence(String dataDirectory) {
    Path dataDir = Paths.get(dataDirectory);
    Files.createDirectories(dataDir);  // Create dir if not exists
    
    this.userPersister = new UserPersister(dataDir.resolve("users.csv"));
    this.friendshipPersister = new FriendshipPersister(dataDir.resolve("friendships.csv"));
    this.groupPersister = new GroupPersister(dataDir.resolve("groups.csv"));
    this.notificationPersister = new NotificationPersister(dataDir.resolve("notifications.csv"));
}
```
**Logic**: Create the data directory and initialize all persisters with their file paths.

#### `saveAll()`
```java
public synchronized void saveAll(Map<String, User> users, 
                                 FriendshipManager friendshipManager,
                                 GroupManager groupManager, 
                                 Map<String, String> notifications) throws IOException {
    userPersister.save(users);
    friendshipPersister.save(new FriendshipData(users, friendshipManager));
    groupPersister.save(new GroupData(users, groupManager));
    notificationPersister.save(notifications);
}
```
**Logic**: 
1. `synchronized` prevents multiple threads from saving at the same time
2. Call save on each persister in order
3. If any fails, exception is thrown and data remains unchanged (atomic writes)

#### `loadAll()`
```java
public void loadAll(Map<String, User> users, 
                   FriendshipManager friendshipManager,
                   GroupManager groupManager, 
                   Map<String, String> notifications) throws IOException {
    userPersister.load(users);
    friendshipPersister.load(new FriendshipData(users, friendshipManager));
    groupPersister.load(new GroupData(users, groupManager));
    notificationPersister.load(notifications);
}
```
**Logic**: Load in order (users first, since friendships/groups need users to exist)

---

### 8. **FriendshipData & GroupData** (Container Classes)

**What they do**: Bundle related data together for easier passing.

```java
public class FriendshipData {
    private final Map<String, User> users;
    private final FriendshipManager friendshipManager;
    
    // Getters...
}
```

**Why needed?**
- `FriendshipPersister` needs both user map (to look up users) and friendship manager (to get friendships)
- Instead of passing two parameters everywhere, pass one container
- Makes code cleaner and more maintainable

---

## 🔄 Data Flow

### Saving Data Flow:
```
Server/Application
    ↓
DataPersistence.saveAll()
    ↓
┌─────────────┬─────────────┬─────────────┬─────────────┐
│UserPersister│Friendship...│GroupPersist.│Notification.│
└──────┬──────┴──────┬──────┴──────┬──────┴──────┬──────┘
       ↓             ↓             ↓             ↓
AbstractCsvPersister.save() (for each)
       ↓             ↓             ↓             ↓
Write to .tmp files
       ↓             ↓             ↓             ↓
Atomic move to final files
       ↓             ↓             ↓             ↓
users.csv     friendships.csv  groups.csv  notifications.csv
```

### Loading Data Flow:
```
users.csv     friendships.csv  groups.csv  notifications.csv
       ↓             ↓             ↓             ↓
AbstractCsvPersister.load() (for each)
       ↓             ↓             ↓             ↓
Parse CSV rows
       ↓             ↓             ↓             ↓
Create objects (Users, Friendships, Groups, Notifications)
       ↓             ↓             ↓             ↓
Populate maps/managers
       ↓             ↓             ↓             ↓
DataPersistence.loadAll()
       ↓
Server/Application has all data restored
```

---

## 📝 Examples

### Example 1: Server Startup

```java
// Server starts
DataPersistence persistence = new DataPersistence("splitwise_data");

Map<String, User> users = new HashMap<>();
FriendshipManager friendshipManager = new FriendshipManager();
GroupManager groupManager = new GroupManager();
Map<String, String> notifications = new HashMap<>();

// Load all data from CSV files
persistence.loadAll(users, friendshipManager, groupManager, notifications);

// Now the server has all user data, friendships, groups, and notifications restored!
```

### Example 2: Server Shutdown

```java
// Server is shutting down, save everything
try {
    persistence.saveAll(users, friendshipManager, groupManager, notifications);
    System.out.println("Data saved successfully!");
} catch (IOException e) {
    System.err.println("Failed to save data: " + e.getMessage());
}
```

### Example 3: What the CSV Files Look Like

**users.csv:**
```csv
username,passwordHash,salt
john,SGVsbG8gV29ybGQ=,U2FsdHlTYWx0
alice,QmFzZTY0RGF0YQ==,U2FsdDEyMzQ=
bob,UGFzc3dvcmQxMjM=,U2FsdHk0NTY=
```

**friendships.csv:**
```csv
user1,user2,debtor,creditor,amount
alice,john,john,alice,25.50
alice,bob,,,
bob,john,bob,john,10.00
```
Translation:
- Alice and John are friends, John owes Alice $25.50
- Alice and Bob are friends, no debt
- Bob and John are friends, Bob owes John $10.00

**groups.csv:**
```csv
groupName,members,debtor,creditor,amount
Roommates,alice;bob;john,john,alice,50.00
Roommates,alice;bob;john,john,bob,30.00
Roommates,alice;bob;john,alice,bob,20.00
Vacation,alice;john,,,
```
Translation:
- Roommates group has 3 members, 3 debts:
  - John owes Alice $50.00
  - John owes Bob $30.00
  - Alice owes Bob $20.00
- Vacation group has 2 members, no debts yet

**notifications.csv:**
```csv
username,notification
john,"Alice paid you $25.50"
bob,"You have been added to group: Roommates"
alice,"Welcome to SplitWise!"
```

---

## 🛡️ Error Handling & Safety

### 1. **Atomic Writes Prevent Corruption**
- Files are written to `.tmp` first
- Only moved to final location if write succeeds
- Server crash during write → old file still intact

### 2. **Validation**
- Users are loaded first (friendships/groups need them)
- Only valid relationships are loaded (both users must exist)
- Invalid CSV rows are skipped (logged but don't crash)

### 3. **Synchronization**
- `saveAll()` is synchronized
- Prevents concurrent writes that could corrupt data
- Multiple threads can read, only one can write

### 4. **Thresholds**
- Debts below $0.00001 are not saved (floating-point errors)
- Prevents accumulation of tiny rounding errors

---

## 🎓 Key Takeaways

1. **Persistence = Save/Load** - Like saving a game, but for server data
2. **CSV = Human-readable storage** - You can open and read these files
3. **Atomic writes = Safety** - Data is never half-written or corrupted
4. **Escaping = Handle special characters** - Commas and quotes in data don't break CSV
5. **Containers = Clean code** - FriendshipData/GroupData bundle related info
6. **Order matters** - Load users before friendships/groups (dependencies)
7. **One persister per data type** - Each has specialized logic for its data

---

## 🤔 Common Questions

**Q: Why CSV instead of a database?**
A: Simplicity! CSV files are:
- Human-readable
- Easy to debug
- No external dependencies
- Good enough for small/medium data

**Q: What if two users save at the same time?**
A: The `synchronized` keyword on `saveAll()` prevents this. Only one thread can save at a time.

**Q: What if the file is corrupted?**
A: Atomic writes prevent corruption during write. If corruption happens externally (disk failure), you'd need backups.

**Q: Why Base64 for passwords?**
A: Password hashes and salts are binary data (byte arrays). Base64 converts them to text so they can be stored in CSV.

**Q: Can I add a new field to User?**
A: Yes, but you need to:
1. Update `UserPersister.writeData()` to write the new field
2. Update `UserPersister.loadFromFile()` to read the new field
3. Update the header in `UserPersister`
4. Existing CSV files will need migration or recreation

---

Hope this helps you understand the persistence package! Feel free to explore the code with this guide as reference. 🚀

