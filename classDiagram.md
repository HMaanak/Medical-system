# Medical Imaging Processing System

A clean, extensible Java design for processing hierarchical imaging data through configurable processing pipelines.

This project is **domain-agnostic**: no medical knowledge is required. Imaging data is treated as structured binary data with metadata, processed through ordered steps.


## ✨ Key Capabilities

* Hierarchical data processing (single element or group treated uniformly)
* Configurable, ordered processing pipelines
* Early termination on failure
* Structured, auditable processing reports
* Batch execution with aggregated statistics


## 🧱 Architecture Overview

The system separates responsibilities into four concerns:

1. **Structure** – how imaging data is organized and traversed
2. **Processing** – what operations are applied to data
3. **Sequencing** – in which order operations run
4. **Coordination** – how multiple exams are executed and aggregated

Each concern is handled by a dedicated abstraction.


## 📦 Core Types

### 1️⃣ `Element`

**Type:** Interface
**Implements:** —
**Extended by:** `ImagingElement`, `ImagingExam` (indirectly as root container)

**Role:** Structural abstraction for all imaging units (leaf or container).

#### Methods

```java
List<Element> getChildren();
void accept(ElementProcessor processor, ImagingExam exam);
```

**Constraints:**

* `getChildren()` never returns `null`
* Leaf elements return an empty list
* `accept()` must:

  * Apply the processor to itself
  * Delegate traversal to children
  * Never decide execution order or stop conditions


### 2️⃣ `ImagingExam`

**Type:** Concrete Class
**Implements:** none (owns `Element` instances)
**Extends:** —

**Role:** Execution owner and composite root.

#### Fields

```java
String examId;                 // non-null, unique
String patientId;              // opaque identifier
String examType;               // metadata only (no branching)
long timestamp;                // epoch millis
List<Element> elements;        // root elements
Map<String, ProcessingResult> report;
```

#### Methods

```java
void process(Pipeline pipeline);
Map<String, ProcessingResult> getReport();
```

**Responsibilities:**

* Owns the processing lifecycle
* Owns the processing report
* Delegates execution to a pipeline

**Does NOT:**

* Traverse elements directly
* Apply processing logic
* Decide step ordering


### 3️⃣ `ImagingElement`

**Type:** Concrete Class
**Implements:** `Element`
**Extends:** —

**Role:** Leaf or intermediate node in the imaging hierarchy.

#### Fields

```java
String elementId;                     // non-null
byte[] rawData;                      // may be null pre-validation
Map<String, Object> metadata;         // non-null
double qualityScore;                  // 0.0 <= score <= 100.0
List<Element> children;               // child elements
```

#### Methods

```java
List<Element> getChildren();
void accept(ElementProcessor processor, ImagingExam exam);
String toString();
```

**Behavior:**

* Applies the processor to itself
* Recursively delegates to children

**Important:**

* Holds data only
* Contains no business rules
* Contains no sequencing logic


### 4️⃣ `ElementProcessor`

**Type:** Interface
**Implemented by:** All processing steps

**Role:** Defines a single, stateless processing operation.

#### Method

```java
boolean process(ImagingElement element, ImagingExam exam);
```

**Return Contract:**

* `true` → continue pipeline
* `false` → stop pipeline immediately

**Constraints:**

* Stateless
* Does not traverse elements
* Updates the exam report


### 5️⃣ `Pipeline`

**Type:** Concrete Class
**Implements:** —
**Extends:** —

**Role:** Execution controller and sequencing owner.

#### Fields

```java
List<ElementProcessor> steps;   // ordered processing steps
```

#### Methods

```java
void execute(ImagingExam exam);
```

**Behavior:**

* Iterates processors in defined order
* For each processor:

  * Traverses all root elements via `accept()`
* Stops execution if a processor returns `false`


## 🧩 Concrete Processing Steps

Each step implements `ElementProcessor` and is independently reusable.

### `DataIntegrityChecker` (implements `ElementProcessor`)

* Validates raw data existence and size
* Fails fast on invalid data

### `Normalizer` (implements `ElementProcessor`)

* Ensures required metadata keys exist
* Applies default values

### `NoiseReducer` (implements `ElementProcessor`)

* Modifies raw data using loops and math
* Updates quality score

### `QualityScorer` (implements `ElementProcessor`)

* Computes final quality score
* Stores numeric metrics

### `Flagger` (implements `ElementProcessor`)

* Flags low-quality elements
* Never stops the pipeline


## 📊 Reporting

### `ProcessingResult`

**Type:** Value Object

#### Fields

```java
String stepName;
Status status;                   // SUCCESS, FAILED, SKIPPED
String message;
Map<String, Number> metrics;
```

Used by `ImagingExam` to store structured results for each step.


## 🚀 Batch Execution

### `Platform` / `Application`

**Type:** Coordinator Class

#### Fields

```java
Queue<ImagingExam> exams;
List<ImagingExam> failedExams;
Map<String, List<ImagingExam>> examsPerType;
```

#### Methods

```java
void processExams(Pipeline pipeline);
Map<String, Double> findAverageScorePerType();
```

**Responsibilities:**

* Orchestrates batch execution
* Aggregates statistics
* Contains no processing logic


## 🔄 Runtime Flow

1. Platform dequeues an exam
2. Exam invokes `pipeline.execute()`
3. Pipeline iterates processors
4. Each processor is applied via `Element.accept()`
5. Elements recursively delegate to children
6. Processor updates report and returns continue/stop
7. Pipeline proceeds or terminates
8. Platform aggregates results


## 🛡️ Design Rules

* Traversal, processing, and sequencing are strictly separated
* Elements are passive data holders
* Processors are stateless and single-responsibility
* Pipelines are configurable and reusable
* No `instanceof`, no `switch`, no branching on exam type


## ✅ Extensibility

* Add a new processing step → implement `ElementProcessor`
* Change execution order → reorder pipeline steps
* Add new element types → reuse `Element` contract
* Extend reporting → evolve `ProcessingResult`

No existing code needs modification.


## 📌 Status

This design is production-ready, exam-safe, and suitable for publication as a reference architecture on GitHub.
