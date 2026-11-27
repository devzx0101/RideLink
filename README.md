# RideLink: Smart Ride-Hailing Dispatch & Fare Simulation System

<div align="center">

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![SQLite](https://img.shields.io/badge/SQLite-07405E?style=for-the-badge&logo=sqlite&logoColor=white)
![GUI](https://img.shields.io/badge/GUI-Java%20AWT-blue?style=for-the-badge)
![Status](https://img.shields.io/badge/Build-Passing-brightgreen?style=for-the-badge)

**A high-performance, multithreaded desktop dispatch and dynamic fare simulation platform modeled after modern urban mobility networks (Uber, Rapido, Ola). Built entirely using pure Core Java (Units I–IV) and embedded SQLite.**

</div>

---

## ⚡ Super Easy Quick Start Guide (Run from Terminal)

Follow these simple steps to download and run the project immediately on any Windows, Mac, or Linux computer.

### Prerequisites
- Make sure **Java (JDK 17 or newer)** is installed. You can check by running `javac -version` in your terminal.

---

### Step 1: Open Terminal / PowerShell

Open **Command Prompt** or **PowerShell** on your computer.

---

### Step 2: Clone the Project & Enter the Folder

Copy and paste these commands into your terminal:

```bash
git clone https://github.com/devzx0101/RideLink.git
cd RideLink/jp
```

---

### Step 3: Compile the Project

Run this exact command to compile the Java code:

- **Windows (Command Prompt / PowerShell):**
  ```powershell
  javac -d bin -cp ".;sqlite-jdbc-3.49.1.0.jar" RideLink.java
  ```

- **Mac / Linux:**
  ```bash
  javac -d bin -cp ".:sqlite-jdbc-3.49.1.0.jar" RideLink.java
  ```

---

### Step 4: Open & Launch the Application

Run this command to open the application window:

- **Windows (Command Prompt / PowerShell):**
  ```powershell
  java -cp "bin;sqlite-jdbc-3.49.1.0.jar" RideLink
  ```

- **Mac / Linux:**
  ```bash
  java -cp "bin:sqlite-jdbc-3.49.1.0.jar" RideLink
  ```

🎉 **That's it!** The RideLink application window will immediately pop open on your screen with the live radar map, dispatch controls, and database ready to use.

---

## 📌 Executive Overview

**RideLink** was engineered to resolve operational gridlocks identified in the local mobility startup **Apex Rides**:
- **Driver Contention (Race Conditions):** Multiple riders booking the exact same driver simultaneously.
- **Suboptimal Spatial Dispatch:** Distant drivers matched while nearer vehicles remain idle.
- **Arbitrary Surge Pricing:** Unregulated price inflation with no algorithmic backing.
- **Revenue Leakage:** Rider cancellations after driver arrival with zero driver compensation.

RideLink solves these challenges using a **multithreaded dispatch engine**, **2D spatial proximity matching via `TreeSet`**, **synchronized concurrency controls**, and **runtime dynamic method dispatch**.

---

## 🏗️ Technical Architecture & Key Modules

```
┌──────────────────────────────────────────────────────────────┐
│                    Presentation Tier (UI)                    │
│   Pure Java AWT: Frame, Canvas (2D Radar), Event Listeners  │
└──────────────────────────────┬───────────────────────────────┘
                               │ User Interactions / Clicks
┌──────────────────────────────▼───────────────────────────────┐
│              Service & Concurrency Tier (Engine)             │
│  - Spatial Nearest-Neighbor Matcher (Euclidean + TreeSet)    │
│  - Dynamic Surge Daemon Thread (Runnable @ MIN_PRIORITY)     │
│  - Parallel Ride Transit Simulation (Threads + sleep)        │
│  - Collections (List, FIFO Queue, Set, Map, Hashtable)       │
└──────────────────────────────┬───────────────────────────────┘
                               │ Parameterized CRUD & Binary I/O
┌──────────────────────────────▼───────────────────────────────┐
│                    Persistence Tier (Data)                   │
│  - SQLite Database (`rides.db`) via JDBC PreparedStatement   │
│  - Low-Level Binary Byte Stream Serialization (`trips.dat`)  │
└──────────────────────────────────────────────────────────────┘
```

---

## 🚀 Key Features & Java Concepts Implemented

### 1. Object-Oriented Hierarchy & Polymorphism
- **Interface Contract (`Rateable`):** Enforces driver rating metrics (`rate()`, `averageRating()`, `feedback()`).
- **Abstract Template (`Ride`):** Encapsulates core journey attributes, `final` method `rideCode()`, and abstract `fare(double surge)`.
- **Multilevel Inheritance:**
  $$\text{Ride} \longrightarrow \text{CarRide (adds AC fee)} \longrightarrow \text{SedanRide (final class, luxury multiplier)}$$
  *(Sibling extensions: `AutoRide`, `BikeRide`)*.
- **Dynamic Method Dispatch:** Polymorphic `Ride` references dynamically resolve specialized fare algorithms at runtime.

### 2. The 7 Collections Framework
- **`ArrayList<Driver>`:** $O(1)$ random-access driver pool traversal.
- **`LinkedList<RideRequest>`:** FIFO queue for incoming ride reservations.
- **`HashSet<String>`:** Instantaneous $O(1)$ lookup for busy driver IDs.
- **`TreeSet<Double>`:** Self-balancing Red-Black tree sorting driver distances to immediately fetch the closest vehicle (`distances.first()`).
- **`HashMap<Integer, Ride>`:** Key-value index of ongoing active trips.
- **`Hashtable<String, Double>`:** Synchronized, thread-safe category rate dictionary.
- **`Vector<String>`:** Thread-safe dynamic telemetry and system audit log.
- **`Iterator`:** Safe in-flight request removal without `ConcurrentModificationException`.

### 3. Concurrency, Multithreading & Synchronization
- **`RideSimulationThread` (`extends Thread`):** Concurrently advances transit stages (`ASSIGNED` $\rightarrow$ `DRIVER_ARRIVED` $\rightarrow$ `IN_TRANSIT` $\rightarrow$ `COMPLETED`).
- **`SurgeCalculator` (`implements Runnable`):** Background daemon running at `Thread.MIN_PRIORITY`, adjusting surge multipliers ($1.0\times$, $1.2\times$, $1.5\times$) based on live fleet utilization.
- **Intrinsic Locks:** `synchronized(driverLock)` eliminates race conditions during allocation; `wait()` and `notifyAll()` coordinate inter-thread dispatch signaling.

### 4. Custom Exception Guard Hierarchy
- Root checked exception: `RideLinkException extends Exception`.
- Domain exceptions:
  - `NoDriverAvailableException`: All category drivers occupied.
  - `InvalidLocationException`: Out-of-bounds city coordinates or identical start/drop points.
  - `CancellationPenaltyException`: Enforces a mandatory **₹50 fee** if cancellation occurs after driver arrival.

### 5. Binary Byte Stream Serialization
- Strictly avoids character streams (`FileWriter`/`Scanner`).
- Serializes primitive trip records directly into `trips.dat` using **`FileOutputStream`** and **`DataOutputStream`**.
- Deserializes using **`FileInputStream`** and **`DataInputStream`**, cross-verifying record counts against the SQLite database.

---

## 🎮 Keyboard Accelerators & Controls

| Shortcut | Action | Description |
| :--- | :--- | :--- |
| **`Ctrl + R`** | **Request Ride** | Matches nearest available driver & reserves trip. |
| **`Ctrl + X`** | **Cancel Ride** | Cancels active reservation (enforces penalty if arrived). |
| **Mouse Click** | **Set Coordinates** | Click anywhere on the 2D Radar Canvas to set Pickup point. |

---

## 👥 Engineering Team

| Registration Number | Name | Primary Responsibilities |
| :--- | :--- | :--- |
| **`AP25110010037`** | **DEVA RAJ YADAV** | Core Architecture, Exception Guard & OOP Hierarchy |
| **`AP25110010538`** | **SATYAM KUMAR** | Entity Modeling, SQLite JDBC Schema & CRUD Engine |
| **`AP25110010152`** | **GOVADA VENKATA SAI SRUTHI** | Collections Framework & Binary Byte Stream Serialization |
| **`AP25110010505`** | **AINAMPUDI MANOJ** | Concurrency, Multithreading & AWT Delegation Event Model |

---

<div align="center">
<sub>Department of Computer Science & Engineering • Built with Core Java & SQLite</sub>
</div>
