# EcommerceC20 — App Development Workflow

This document defines the mandatory multi-agent delivery workflow for every feature, enhancement, refactor, or non-trivial task in **EcommerceC20** (`com.route.ecommercec20`).

> Enforced automatically via `.agents/rules/app-workflow.md` and `AGENT.md` (§0).

---

## Pipeline Overview

```mermaid
flowchart TD
    Req["User Task Request"] --> S1["1. system-design-architect<br/>Read LLD, BRD, PRD, Postman API & design-system skill<br/>Build detailed design & plan"]
    S1 --> Gate{"User Discussion &<br/>Plan Confirmation?"}
    Gate -- "Changes requested" --> S1
    Gate -- "Confirmed" --> S2["2. senior-android-compose-engineer<br/>Implement approved design"]
    S2 --> QAOpt{"User explicitly<br/>requested testing?"}
    QAOpt -- "Yes" --> S3["3. mobile-qa-engineer (Optional)<br/>Test feature (Unit / Compose UI / Appium)"]
    S3 --> Bugs{"Bugs found?"}
    Bugs -- "Yes (Return to fix)" --> S2
    Bugs -- "No" --> S4
    QAOpt -- "No (Skip QA)" --> S4["4. security-audit-agent<br/>OWASP MASVS & AGENT.md §7 audit"]
    S4 --> SecFix{"Critical/High<br/>issues?"}
    SecFix -- "Yes" --> S2
    SecFix -- "No" --> S5["5. documentation-agent<br/>Sync docs/ & walkthrough history"]
    S5 --> S6["6. git-expert<br/>Hygiene check & Conventional Commit"]
```

---

## Stage-by-Stage Specification

### Stage 1 — System Design & Planning *(Mandatory)*
- **Agent:** `.agents/agents/system-design-architect.md` (`system-design-architect`)
- **Required Reading (Ground Truth):**
  - `docs/LLD.md`
  - `docs/BRD.md`
  - `docs/PRD.md`
  - `docs/api/Route_Ecommerce_App.postman_collection.json`
  - `.agents/skills/design-system/SKILL.md`
  - `AGENT.md`
- **Responsibilities:**
  - Analyze requirements against existing architecture, API contracts, and UI design tokens.
  - Produce a detailed architectural design & implementation plan (Mermaid diagrams, package/file structure, DTOs/Entities/Mappers, MVI `State`/`Action`/`UIEvent`, Hilt DI bindings, `@Serializable` routes, design-system alignment, edge cases, and risks).
- **Approval Gate:**
  - Discuss the design and plan with the user.
  - **STOP and wait for explicit user confirmation** before handing off to Stage 2. Iterate with `system-design-architect` if changes are requested.

---

### Stage 2 — Implementation *(Mandatory)*
- **Agent:** `.agents/agents/senior-android-compose-engineer.md` (`senior-android-compose-engineer`)
- **Inputs:** User-confirmed design & plan from Stage 1, `AGENT.md`, and `.agents/skills/design-system/SKILL.md`.
- **Responsibilities:**
  - Implement the approved design across `data/`, `domain/`, `presentation/`, Hilt DI modules, Navigation routes, EN/AR string resources (`values/strings.xml`, `values-ar/strings.xml`), RTL layout support, accessibility, and `Modifier.testTag(...)`.
  - Verify compilation and lint (`./gradlew compileDebugKotlin lintDebug`).
  - Deliver a structured handoff summary (files changed, composables, DI bindings, routes, string keys, verification results).

---

### Stage 3 — QA Testing & Bug-Fix Loop *(Optional)*
- **Agent:** `.agents/agents/mobile-qa-engineer.md` (`mobile-qa-engineer`)
- **Activation Rule:** **Optional by default.** Skip this stage unless the user **explicitly** requests testing (e.g., unit tests, Compose UI tests, or Appium emulator verification).
- **Responsibilities:**
  - Author and run JUnit 4 unit tests, Compose UI tests, and/or Appium (`UiAutomator2`) emulator tests against `docs/PRD.md` acceptance criteria.
- **Bug-Fix Loop:**
  1. If any bug or regression is found, `mobile-qa-engineer` produces a defect report (severity, repro steps, expected vs. actual, logs/screenshots).
  2. The defect report is passed back to `senior-android-compose-engineer` to fix.
  3. After the fix, the task returns to `mobile-qa-engineer` to re-test.
  4. Repeat until all defects are resolved and QA passes.

---

### Stage 4 — Security Audit *(Mandatory)*
- **Agent:** `.agents/agents/security-audit-agent.md` (`security-audit-agent`)
- **Responsibilities:**
  - Perform a read-only OWASP MASVS & `AGENT.md` §4/§7 security audit (secrets/PII leaks, DataStore/Keystore storage, TLS/Chucker/logging gating, Manifest permissions & exported components, R8 keep rules, auth & input validation).
- **Remediation Gate:**
  - If any `CRITICAL` or `HIGH` issue is found, hand it back to `senior-android-compose-engineer` to fix and re-audit with `security-audit-agent` before proceeding.

---

### Stage 5 — Documentation Sync *(Mandatory)*
- **Agent:** `.agents/agents/documentation-agent.md` (`documentation-agent`)
- **Responsibilities:**
  - Synchronize all affected documentation in `docs/` per `AGENT.md` §3 & §24:
    - `docs/LLD.md`
    - `docs/03-routing.md`
    - `docs/04-theme-and-ui-components.md`
    - `docs/08-dependency-injection.md`
    - `docs/09-network-layer.md`
    - `docs/13-feature-<name>.md`
    - `docs/walkthroughs/YYYY-MM-DD_<slug>.md` + `docs/walkthroughs/README.md`

---

### Stage 6 — Git Commit *(Mandatory)*
- **Agent:** `.agents/agents/git-expert.md` (`git-expert`)
- **Responsibilities:**
  - Run pre-commit hygiene checks (`git status`, `git diff`, verifying zero secrets, credentials, or build artifacts).
  - Stage and create clean, atomic Conventional Commits per `AGENT.md` §2.

---

## Quick Reference Table

| Stage | Agent | Mandatory? | Loop / Gate |
| --- | --- | --- | --- |
| 1. Design & Plan | `system-design-architect` | Yes | **User confirmation required** before Stage 2 |
| 2. Implement | `senior-android-compose-engineer` | Yes | Receives fixes from Stage 3 / Stage 4 if needed |
| 3. QA Testing | `mobile-qa-engineer` | **Optional** (explicit user request only) | Bug found → Stage 2 fix → Stage 3 re-test |
| 4. Security Audit | `security-audit-agent` | Yes | `CRITICAL`/`HIGH` → Stage 2 fix → Stage 4 re-audit |
| 5. Docs Sync | `documentation-agent` | Yes | Updates `docs/` & walkthroughs |
| 6. Git Commit | `git-expert` | Yes | Hygiene audit & Conventional Commits |
