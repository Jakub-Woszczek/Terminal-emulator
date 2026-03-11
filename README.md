# Terminal Buffer

### Class Structure

```
TerminalBuffer          ← public API facade
├── Screen              ← live editable grid, holds cursor
└── Scrollback          ← read-only history of evicted rows
     ↑
  TextGrid              ← base class with shared content access methods
```

**TextGrid** is a base class holding `rows` (ArrayList of `CharacterCell[]`) and shared read methods: `getChar`, `getAttributes`, `getLine`, `getAsString`. Both `Screen` and `Scrollback` inherit from it, avoiding duplication.

**Screen** handles cursor logic, writing, scrolling. When the last row is full and a new character is written, the top row is evicted and returned to `TerminalBuffer`, which passes it to `Scrollback`.

**TerminalBuffer** is a facade — it delegates all calls to `Screen` or `Scrollback` and coordinates the eviction pipeline between them.

### Key Decisions

**ArrayList over ArrayDeque for row storage**

Rows are stored as `ArrayList<CharacterCell[]>`. `ArrayDeque` would give O(1) `removeFirst()` on scroll, but content access methods require `get(row)` by index — which `ArrayDeque` doesn't support cleanly. Since the screen is bounded at ~50 rows, `ArrayList.remove(0)` shifts at most 50 pointers — negligible in practice. I've chosen clarity and O(1) random access over theoretical scroll performance.

**Columns as plain arrays `CharacterCell[]`**

Column width is fixed — it never changes dynamically. Plain arrays give O(1) access and are simpler than `ArrayList<CharacterCell>`.

**writeChar returns evicted row**

`Screen.writeChar()` returns the evicted `CharacterCell[]` when scrolling occurs, or `null` otherwise. This keeps scroll logic inside `Screen` while letting `TerminalBuffer` decide what to do with evicted rows (pass to scrollback). Separation of concerns.

**Two cursor movement methods**

`setCursorPosition(row, col)` — represents mouse click, jumps directly.
`moveCursor(CursorDirection)` — represents arrow keys, moves one cell at a time. Both share the same bounds validation via `setCursorPosition`.


## Build

```bash
./gradlew build
./gradlew test
```

## Possible Improvements

- **Wide character support** — CJK and emoji occupy 2 cells.
  - Solution is to make enum with (EMOJI_LEFT,EMOJI_RIGHT) to be as char (need to add attribute to character cell), when emoji is added, i just paste char with left_enum, step left, and right_enum. When added at the end of line (one place before wrap), I just have to jump to next line
- **Resize** — changing screen dimensions would require reflowing content. Strategy decision: either truncate or wrap existing rows.
  - Copy all chars from screen and trim empty cells from bottom `S`
  - Create new shorter arrays (if `len(S)`>`Screen.area` -> slice from end of `S` (there will some left to scrollback) else slice from begging
  - Those left for scrollback just add at the end of scrollback string `S_scrollback`, and just slice them till `maxScrollbackSize` is reached
- **Insert across multiple lines** — current `insertText` collects content from cursor to end of screen, but edge cases around scrollback interaction during insert are not fully handled.

**To be continued...**