# Khadamat Admin Desktop Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task.

**Goal:** Swing back-office for the Khadamat marketplace, using the SAME MySQL `khadamat` schema as the Android app.
**Architecture:** UI (Swing) -> Service (rules, transactions) -> DAO (JDBC via `Database`) -> MySQL. Unchecked `KhadamatException` hierarchy; all DB work in `SwingWorker` (`Async.run`).
**Tech Stack:** Java 17, Maven, Swing + FlatLaf, mysql-connector-j 8.4, jbcrypt 0.4, JFreeChart (phase 4), OpenPDF (phase 5), JUnit 5.
**Spec:** docs/superpowers/specs/2026-12-05-admin-desktop-design.md

## Global Constraints
- Existing tables are never altered; only `admin_audit_log` is added (SchemaBootstrap).
- Every Java file starts with the TP1 header; all UI texts live in `messages_fr.properties`.
- Backend rules mirrored: login 5 failures = 15 min lock; verification only from PENDING, reject needs a note, professional is notified; reports OPEN->IN_REVIEW->CLOSED (+`closed_at`).
- `db.properties` (password, CIN key) is never committed.

## Review Focus
- Wrong/blank/huge input on every form -> ValidationException, never a stack trace.
- MySQL stopped or wrong password -> clear French message, app does not freeze.
- Two actions on the same row (already processed verification) -> BusinessRuleException, no double notification.
- Empty database (no bookings) -> dashboard shows zeros, charts do not crash.
- CIN key absent or wrong -> CIN shown as masked, never an exception dialog.

## Tasks (one per phase; each ends with a report: done / to test / missing)
1. **P1 Skeleton + login** (DONE): pom, config, exceptions, Database/Tx, SchemaBootstrap, AuthService + tests, Login/Main frames.
2. **P2 Users + verifications (+audit viewer data)**: UserDao.search/updateStatus/revokeTokens, ProfessionalDao.findPending/setVerification, NotificationDao.insert, CinCrypto (+test with a value produced by the backend), VerificationService, UserAdminService, panels.
3. **P3 Reports, bookings, categories**: ReportDao/ReportService (+ chat messages read-only), BookingDao (+history), CategoryDao/CategoryService, panels.
4. **P4 Dashboard + risk score**: StatsDao, StatsService, RiskScoreService (+tests), JFreeChart panels, 15 s auto-refresh.
5. **P5 Export, audit viewer, polish**: CSV/PDF export, AuditPanel, README, runnable jar.
