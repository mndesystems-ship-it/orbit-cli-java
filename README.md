⚠️ ARCHIVED / MOVED

This project is no longer maintained.
Development has moved to:
https://github.com/mndesystems-ship-it/orbit-java

# Orbit CLI

Orbit CLI is a strict, fail-closed command-line tool for working with **Orbit Protocol v1.0** intents.

It provides a minimal reference implementation for creating, validating, and transporting Orbit intents without interpretation or execution.

---

## Scope

### What this tool does
- Create valid Orbit v1.0 intent JSON
- Validate Orbit intents strictly against the specification
- Export validated intents to NFC (NDEF)
- Export validated intents to QR code (PNG)
- Decode Orbit NDEF payloads back to JSON and validate them

### What this tool does not do
- Execute actions
- Perform automation
- Interpret intent semantics
- Provide workflows or chaining
- Modify or extend the Orbit protocol

This CLI exists to enforce correctness, not convenience.

---

## Design Principles

- **Fail-closed**: invalid input is rejected, never guessed
- **Deterministic**: the same input always produces the same result
- **Transport-agnostic**: QR and NFC carry the same raw payload
- **Minimal surface area**: no optional behavior, no extensions

---

## Installation

Orbit CLI is distributed as a single runnable JAR.

### Requirements
- Java 21 or newer

### Run
```bash
java -jar orbit-cli-0.1.0.jar
