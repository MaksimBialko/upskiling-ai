## Slide 1: Title Slide

* **Layout Style:** Title Slide (Centered or Modern Left-Aligned with Tech Graphic)
* **Main Title:** Child360 Chat
* **Subtitle:** AI-Powered Behavioral & Academic Coach
* **Context Badge:** AI Upskilling Program – 1st Demo Session Concept Design
* **Presenter Info:** [Your Name / Team Name]
* **Visual Concept:** A clean, professional tech background featuring Java, Spring Boot, React, and AI icons.

---

## Slide 2: Project Overview & The Problem

* **Layout Style:** Two-Column Comparison / Bullet Points
* **Slide Title:** Why Child360 Chat? (Problem & Value)
* **Column 1: The Problem**
  * Parents and educators struggle to connect daily outbursts, tantrums, or homework avoidance with underlying emotional drivers and academic stressors.
  * Professional psychological advice is costly, slow, and hard to access instantly when incidents occur.
* **Column 2: The Solution & Value**
  * **Real-Time Guidance:** Instant psychological interpretations and actionable advice via an interactive chat interface.
  * **Context-Aware:** Factors in environmental stressors like sleep deprivation, illness, or upcoming exams.
  * **Longitudinal Tracking:** Maintains a permanent record of past behaviors and successful strategies.

---

## Slide 3: Environment Setup & Tech Stack

* **Layout Style:** 4-Box Grid or Icon List
* **Slide Title:** Enterprise-Grade Tech Stack & Environment
* **Box 1: Frontend Development**
  * **Tech:** React + Vite
  * **Purpose:** Fast local development, responsive chat UI, and seamless student selection.
* **Box 2: Backend Core**
  * **Tech:** Java 25, Gradle 10, Spring Boot 4
  * **Purpose:** REST controllers, Spring Data JPA, and robust service layer logic.
* **Box 3: Database Layer**
  * **Tech:** Relational Database (H2 / PostgreSQL)
  * **Purpose:** Secure, persistent record-keeping for students and behavioral logs.
* **Box 4: AI Integration**
  * **Tech:** LLM API Client (Real-Time)
  * **Purpose:** Dynamic prompt enhancement and live behavioral analysis.

---

## Slide 4: Database Design (The 2-Table Schema)

* **Layout Style:** Schema Diagram representation with two distinct tables
* **Slide Title:** Lean Database Architecture (2 Core Tables)
* **Table 1: `students` (Demographics)**
  * `id` (Long, PK) — Unique identifier
  * `name` (String) — Child's first name
  * `surname` (String) — Child's last name
  * `age` (Integer) — Age in years
  * `sex` (String) — Biological sex / gender
* **Table 2: `behavior_logs` (Events & History)**
  * `id` (Long, PK) — Unique log ID
  * `student_id` (Long, FK) — Links to student profile
  * `behavior_request` (Text) — User's chat description of the incident
  * `recommendation` (Text) — AI-generated psychological advice
  * `day` (Timestamp) — Date and time of the event
  * `notes` (Text) — Contextual tags (*e.g., math exam, sick, bad sleep*)

---

## Slide 5: Core Workflow & Real-Time AI Interaction

* **Layout Style:** 5-Step Process Flow / Timeline
* **Slide Title:** End-to-End Workflow & Real-Time AI
* **Step 1: Student Selection**
  * User selects a child from the dropdown in the React UI (e.g., Leo, Age 8).
* **Step 2: Chat Input & Context**
  * User types behavior (*"Crying over math"*) and optional notes (*"Math test tomorrow"*).
* **Step 3: Backend Prompt Enhancement**
  * Backend queries SQL for student profile + past 5 behavior logs to build an enriched psychological prompt.
* **Step 4: Real-Time LLM Call**
  * The enriched prompt is sent instantly to the LLM; a live recommendation is generated.
* **Step 5: Database Persistence**
  * The interaction is saved to SQL and the response is rendered in the React chat UI.

---

## Slide 6: Summary & Next Steps

* **Layout Style:** Status Checklist & Closing
* **Slide Title:** Current Status & Next Steps
* **Milestones Achieved:**
  * ✅ PoC concept defined and aligned with Jira requirements.
  * ✅ Database schema optimized (2 relational tables: `students` & `behavior_logs`).
  * ✅ Architecture locked in (Java 25 / Spring Boot 4 + React / Vite + Real-Time AI).
* **Next Objectives:**
  * 🚀 Initialize local development environment and Spring Boot scaffolding.
  * 🎯 Build out the React chat interface for the live coding demo.
* **Closing:** *"Thank you! Open for feedback, questions, or suggestions."*