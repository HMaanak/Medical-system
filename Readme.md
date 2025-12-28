# Medical Imaging Processing System

This repository contains a **Java-based medical imaging processing system** using **Composite** and **Chain of Responsibility** design patterns.
It demonstrates a scalable and maintainable way to process imaging exams composed of multiple elements.


## Table of Contents

* [Overview](#overview)
* [Design Patterns](#design-patterns)
* [Class Diagram](#class-diagram)
* [Classes](#classes)

  * [Element](#1-element-interface-composite-pattern)
  * [ImagingElement](#2-imagingelement-class-leaf--composite-composite-pattern)
  * [ImagingExam](#3-imagingexam-class-composite-root-composite--chain-of-responsibility)
  * [ElementProcessor](#4-elementprocessor-interface-chain-of-responsibility)
  * [Processors](#5-processors-classes-concrete-handlers-chain-of-responsibility)
  * [ProcessingResult](#6-processingresult-class-value-object)
  * [Pipeline](#7-pipeline-class-executes-chain)
  * [Platform](#8-platform-class-application--batch-runner)


## Overview

* The system processes **medical imaging exams** (CT, MRI, etc.), each containing multiple imaging elements.
* Each element is validated, normalized, noise-reduced, scored for quality, and optionally flagged.
* Exams are processed using a **pipeline** of processors, and results are stored per element.
* The system can report failed exams, processed exams, and aggregate quality scores.


## Design Patterns

* **Composite Pattern:**

  * `Element` interface, `ImagingElement` class, and `ImagingExam` class
  * Allows **nested imaging elements** to be processed uniformly.

* **Chain of Responsibility / Pipeline:**

  * `ElementProcessor` interface and concrete processor classes
  * `Pipeline` executes processors in order, stopping if a critical failure occurs


## Class Diagram

The system is organized into the following classes:


### 1. Element (Interface – Composite Pattern)

**Role:** Component of composite structure

**Methods:**

| Name                      | Return Type     | Visibility | Description                                                                  |
| ------------------------- | --------------- | ---------- | ---------------------------------------------------------------------------- |
| `getChildren()`           | `List<Element>` | public     | Returns children elements                                                    |
| `accept(processor, exam)` | `boolean`       | public     | Accepts a processor and executes processing on this element and its children |


### 2. ImagingElement (Class – Leaf / Composite – Composite Pattern)

**Extends / Implements:** `Element`

**Fields:**

| Name           | Type                 | Constraint / Notes                    |
| -------------- | -------------------- | ------------------------------------- |
| `elementId`    | `String`             | Unique ID of the element              |
| `rawData`      | `byte[]`             | Imaging raw data                      |
| `metaData`     | `Map<String,Object>` | Optional metadata (default empty map) |
| `children`     | `List<Element>`      | Child elements (default empty list)   |
| `qualityScore` | `double`             | Score between 0 and 100, default 0    |

**Methods:**

| Name                      | Return Type          | Visibility | Description                                                               |
| ------------------------- | -------------------- | ---------- | ------------------------------------------------------------------------- |
| `accept(processor, exam)` | `boolean`            | public     | Processes this element using the processor, then recursively its children |
| `getChildren()`           | `List<Element>`      | public     | Returns child elements                                                    |
| `getQualityScore()`       | `double`             | public     | Getter for quality score                                                  |
| `setQualityScore(score)`  | `void`               | public     | Setter for quality score                                                  |
| `getElementId()`          | `String`             | public     | Getter for element ID                                                     |
| `getRawData()`            | `byte[]`             | public     | Getter for raw data                                                       |
| `getMetaData()`           | `Map<String,Object>` | public     | Getter for metadata                                                       |


### 3. ImagingExam (Class – Composite Root – Composite + Chain of Responsibility)

**Fields:**

| Name        | Type                            | Constraint / Notes                       |
| ----------- | ------------------------------- | ---------------------------------------- |
| `examId`    | `String`                        | Unique exam ID                           |
| `patientId` | `String`                        | Patient identifier                       |
| `examType`  | `String`                        | Type of exam (CT, MRI, etc.)             |
| `timeStamp` | `long`                          | Exam timestamp                           |
| `elements`  | `List<Element>`                 | List of top-level elements               |
| `report`    | `Map<String, ProcessingResult>` | Stores results per element per processor |

**Methods:**

| Name                                        | Return Type                    | Visibility | Description                                   |
| ------------------------------------------- | ------------------------------ | ---------- | --------------------------------------------- |
| `process(pipeline)`                         | `void`                         | public     | Executes pipeline on all elements             |
| `hasFailed()`                               | `boolean`                      | public     | True if any result has status `FAILED`        |
| `addResult(processorName, element, result)` | `void`                         | public     | Adds result for a given element and processor |
| `getAverageQualityScore()`                  | `double`                       | public     | Computes average quality of all elements      |
| `getExamId()`                               | `String`                       | public     | Getter                                        |
| `getPatientId()`                            | `String`                       | public     | Getter                                        |
| `getExamType()`                             | `String`                       | public     | Getter                                        |
| `getTimeStamp()`                            | `long`                         | public     | Getter                                        |
| `getElements()`                             | `List<Element>`                | public     | Getter                                        |
| `getReport()`                               | `Map<String,ProcessingResult>` | public     | Getter                                        |


### 4. ElementProcessor (Interface – Chain of Responsibility)

**Methods:**

| Name                     | Return Type | Visibility | Description                                        |
| ------------------------ | ----------- | ---------- | -------------------------------------------------- |
| `process(element, exam)` | `boolean`   | public     | Process an element; returns false to stop pipeline |


### 5. Processors (Classes – Concrete Handlers – Chain of Responsibility)

**Implements:** `ElementProcessor`

| Class                  | Description                                           |
| ---------------------- | ----------------------------------------------------- |
| `DataIntegrityChecker` | Checks if raw data exists; sets `FAILED` if missing   |
| `Normalizer`           | Normalizes metadata fields                            |
| `NoiseReducer`         | Reduces noise in raw data                             |
| `QualityScorer`        | Computes quality score based on raw data and metadata |
| `Flagger`              | Flags elements below a threshold quality              |


### 6. ProcessingResult (Class – Value Object)

**Fields:**

| Name       | Type                 | Notes                          |
| ---------- | -------------------- | ------------------------------ |
| `stepName` | `String`             | Processor name                 |
| `status`   | `Status` enum        | `SUCCESS`, `FAILED`, `SKIPPED` |
| `message`  | `String`             | Description                    |
| `metrics`  | `Map<String,Number>` | Optional numeric metrics       |

**Methods:**

* Getters for all fields


### 7. Pipeline (Class – Executes Chain)

**Fields:**

| Name    | Type                     | Notes              |
| ------- | ------------------------ | ------------------ |
| `steps` | `List<ElementProcessor>` | Ordered processors |

**Methods:**

| Name            | Return Type | Visibility | Description                                                               |
| --------------- | ----------- | ---------- | ------------------------------------------------------------------------- |
| `execute(exam)` | `void`      | public     | Traverses elements, executes processors in order, stops if failure occurs |


### 8. Platform (Class – Application / Batch Runner)

**Fields:**

| Name             | Type                 | Notes                        |
| ---------------- | -------------------- | ---------------------------- |
| `exams`          | `Queue<ImagingExam>` | Exams to process             |
| `failedExams`    | `List<ImagingExam>`  | Failed exams                 |
| `processedExams` | `List<ImagingExam>`  | Successfully processed exams |

**Methods:**

| Name                     | Return Type         | Visibility | Description                                                         |
| ------------------------ | ------------------- | ---------- | ------------------------------------------------------------------- |
| `addExam(exam)`          | `void`              | public     | Adds exam to queue                                                  |
| `processExams(pipeline)` | `void`              | public     | Processes all exams through pipeline, separates failed vs processed |
| `findAverageScore()`     | `double`            | public     | Computes average quality score for all processed exams              |
| `getFailedExams()`       | `List<ImagingExam>` | public     | Returns failed exams                                                |
| `getProcessedExams()`    | `List<ImagingExam>` | public     | Returns processed exams                                             |
| `printReports()`         | `void`              | public     | Prints detailed report of all exams                                 |


### Notes

* Composite pattern allows nested imaging elements.
* Chain of responsibility executes processors in a pipeline with early stop on failure.
* Designed for batch processing of medical imaging exams.

