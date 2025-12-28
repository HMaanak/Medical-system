# Medical Imaging Processing System

### (Explained for a non-medical developer)

Think of this as a **file-processing and validation system**, not healthcare.

An “exam” is just a **container of binary data chunks** with metadata.

---

## 1️⃣ Core Domain Objects (What Exists)

### ImagingExam

Represents **one upload session**.

It contains:

* `examId : String`
* `patientId : String` (opaque ID, no logic)
* `examType : String` (e.g. `"MRI"`, `"CT"`, `"XRAY"`)
* `timestamp : long`
* A **collection of imaging elements** (see below)
* A mutable **processing report**

What it must support:

* Accept processing operations
* Provide access to its child elements
* Aggregate results from children

---

### ImagingElement (VERY IMPORTANT)

This is a **generic data unit**.

Every imaging unit — big or small — must expose the same behaviors.

Each element has:

* `elementId : String`
* `rawData : byte[]` (can be fake data)
* `metadata : Map<String, Object>`
* `qualityScore : double` (0.0 – 100.0)
* A list of child `ImagingElement`s (may be empty)

Every element must support:

* Being processed
* Returning its children
* Updating its own metadata and quality score

Examples of elements:

* Whole exam
* Image series
* Single image slice

But **your code must not care which one it is**.

---

## 2️⃣ Processing Concept (What Happens)

Processing is a **pipeline of steps**.

Each step:

* Receives an `ImagingExam`
* Traverses its elements
* Optionally modifies data or metadata
* Decides whether processing continues

---

## 3️⃣ Processing Steps (Concrete, Non-Medical)

You don’t need medical knowledge.
Treat these as **generic data transformations**.

### Step A: Data Integrity Check

Purpose:

* Ensure `rawData` is not null
* Ensure size > minimum threshold

Behavior:

* Iterates over all imaging elements
* If ANY element fails → stop processing
* Records failure in the report

---

### Step B: Normalization

Purpose:

* Standardize metadata

Behavior:

* Loops over all elements
* Ensures keys like:

  * `"resolution"`
  * `"bitDepth"`
  * `"encoding"`
* Missing values are filled with defaults

---

### Step C: Noise Reduction (Fake but Structured)

Purpose:

* Simulate data cleaning

Behavior:

* Iterates over `rawData`
* Uses loops to:

  * Clamp values
  * Reduce variance (simple math)
* Updates `qualityScore`

---

### Step D: Quality Scoring

Purpose:

* Assign a numerical score

Behavior:

* Uses:

  * Data size
  * Metadata completeness
* Computes score using loops
* Stores score in element

---

### Step E: Flagging

Purpose:

* Detect suspicious data

Behavior:

* If quality score < threshold:

  * Add `"FLAGGED"` tag to metadata
* Processing continues

---

## 4️⃣ Processing Report (What We Track)

You must maintain a report containing:

* Steps executed
* Steps skipped
* Failure reason (if any)
* Number of elements processed
* Average quality score

This report belongs to the **exam**, not the steps.

---

## 5️⃣ Batch Processing Requirements

You must support:

* A list of exams
* Running them through different pipelines
* Collecting:

  * Total processed
  * Total failed
  * Average scores per exam type

You **must use loops and collections heavily**.

---

## 6️⃣ Constraints (Engineering Rules)

I will reject the solution if I see:

* `instanceof`
* Logic depending on `"MRI"` vs `"CT"`
* One giant processor class
* Direct references between steps
* Hardcoded step sequences

I expect:

* Abstractions
* Separation of concerns
* Extension points

---

## 7️⃣ What I Expect You to Build First (Order Matters)

### Phase 1

* Imaging elements hierarchy
* Traversal logic
* Fake data generation

### Phase 2

* Processing step abstraction
* Processing pipeline execution

### Phase 3

* Reporting
* Batch execution
* Statistics

---

## 8️⃣ How I Will Test Your Design

I will ask you to:

* Add a new processing step without touching existing ones
* Apply processing to a single element OR full exam
* Reorder steps dynamically
* Process 1 exam vs 1000 exams

If your design resists these changes — it’s wrong.

---

## Final Senior Advice

Don’t think “medical”.
Think:

* **Tree traversal**
* **Sequential responsibility**
* **Mutable data flowing forward**

If you get stuck:

* You chose the wrong abstraction
* Not the wrong syntax

Start coding **only after** you sketch:

* Data flow
* Ownership
* Mutability points

When you have a draft:

* Show me the interfaces first
  That’s where architecture lives.
