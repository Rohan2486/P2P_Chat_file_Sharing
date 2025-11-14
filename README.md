# Java Multithreaded Chat Application

A complete multithreaded client–server chat system built using **Java**, featuring real-time messaging, file transfer, chat-history storage, and an AWT-based GUI interface.

---

## 📌 Project Components

### **Core Classes**

#### **User.java**
- Represents each user.
- Stores: username, IP address, port, online status.

#### **Message.java**
- Handles all message types:
  - Text messages  
  - File messages  
  - System notifications  
- Includes timestamps and type identification.

#### **Server.java**
- Multithreaded server using `ExecutorService`.
- Uses a `BlockingQueue` to store incoming messages.
- Handles concurrent clients.
- Dispatches messages in a synchronized manner.

#### **ClientHandler.java**
- Handles communication with each connected client.
- Manages per-client input/output streams.

#### **Client.java**
- Connects to the server.
- Sends and receives both text and files.
- Uses a background thread for message listening.

#### **ChatHistory.java**
- Persists chat logs using file I/O.
- Uses locks for thread-safe writing.
- Automatically creates history files.

#### **ChatGUI.java**
- AWT-based graphical chat interface.
- Allows:
  - Connecting to server  
  - Sending messages  
  - Sending files  
- Automatically saves received files in `received_files/`

---

## 🧠 Learning Outcomes Covered

### ✔ **Multithreading**
- `ExecutorService` thread pool in server.
- Individual threads for:
  - Client handling  
  - Message processing  
  - Client message listener  

### ✔ **Synchronization**
- `BlockingQueue` ensures thread-safe message queues.
- Synchronized collections for client lists.
- Lock objects for history file access.

### ✔ **File I/O**
- Chat logs saved as `.txt` files.
- File transfer supported.
- Auto-creation of directories for received files.

### ✔ **OOP Design**
- Strong separation of concerns.
- Interface-based architecture (`MessageListener`).
- Encapsulation and abstraction applied correctly.

---

## 🚀 How to Use the Application

### **1. Start the Server**
```bash
javac Server.java
java Server 8888

javac ChatGUI.java
java ChatGUI
