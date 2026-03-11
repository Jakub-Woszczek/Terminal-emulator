# Terminal Text Buffer Implementation

Implement a **terminal text buffer** — the core data structure that terminal emulators use to store and manipulate displayed text.

When a shell sends output, the terminal emulator updates this buffer, and the UI renders it.

---

## Terminal Buffer Model

A terminal buffer consists of a **grid of character cells**. Each cell can have:

- **Character** (or empty)
- **Foreground color**: default, or one of 16 standard terminal colors
- **Background color**: default, or one of 16 standard terminal colors
- **Style flags** (at minimum):
  - bold
  - italic
  - underline

The buffer maintains a **cursor position**, indicating where the next character will be written.

---

## Logical Structure

The buffer has two logical parts:

### Screen
- The last **N lines** that fit the screen dimensions (e.g., `80×24`)
- This is the **editable part**
- This is what the **user currently sees**

### Scrollback
- Lines that **scrolled off the top of the screen**
- Preserved for **history**
- **Unmodifiable**
- Users can **scroll up** to view them

---

# Terminal Buffer Requirements

## Basic Operations

Implement a `TerminalBuffer` class (or equivalent) supporting the following operations.

---

## Setup

- Configurable **initial width**
- Configurable **initial height**
- Configurable **maximum scrollback size** (number of lines)

---

## Attributes

- Set **current attributes**:
  - foreground color
  - background color
  - styles

These attributes must be applied to **subsequent edits**.

---

## Cursor

- Get/set cursor position `(column, row)`
- Move cursor:
  - up
  - down
  - left
  - right  
  by **N cells**

Constraints:

- Cursor **must not move outside screen bounds**

---

## Editing

Operations that **use the current cursor position and attributes**:

- **Write text on a line**, overriding current content  
  - Moves the cursor
- **Insert text on a line**, possibly wrapping the line  
  - Moves the cursor
- **Fill a line** with a character (or empty)

Operations that **do not depend on cursor position or attributes**:

- Insert an **empty line at the bottom of the screen**
- **Clear the entire screen**
- **Clear the screen and scrollback**

---

## Content Access

- Get **character at position** (from screen or scrollback)
- Get **attributes at position** (from screen or scrollback)
- Get **line as string** (from screen or scrollback)
- Get **entire screen content as string**
- Get **entire screen + scrollback content as string**

---

# Bonus Challenges

If you complete the core requirements and want an additional challenge:

### Wide Characters
Some characters (e.g., **CJK ideographs, emoji**) occupy **2 cells** in terminals.

Handle:

- Writing such characters
- Cursor movement around them

### Resize

Allow changing the **screen dimensions**.

Content handling strategy is **your design decision**.

---

# Technical Constraints

- **Language**: Java or Kotlin
- **External libraries**: Not allowed (except for testing)
- **Testing framework**: Any is allowed
- **Build tool**:
  - Gradle **or**
  - Maven

---

# Expected Results

Before submitting the task, explain:

- Your **solution**
- **Trade-offs**
- **Design decisions**

If you have ideas for improvements that you **didn't have time to implement**, mention them as well.

---

# Repository Requirements

Attach a link to a **public Git repository** (GitHub, GitLab, etc.).

The repository should contain:

## Source Code
- Complete implementation

## Build Configuration
- A build file that **compiles the project**

## Unit Tests
- **Comprehensive test coverage**
- **Edge cases**
- **Boundary conditions**
- Tests should **document expected behavior**

## Git History
- **Incremental commits** showing development progress
- **Clear and descriptive commit messages**
- Separation between:
  - **new features**
  - **refactoring**