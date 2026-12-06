# Talk and Defuse

![Java 21](https://img.shields.io/badge/Java-21-orange)
![JavaFX 21.0.2](https://img.shields.io/badge/JavaFX-21.0.2-blue)
![Build: Maven](https://img.shields.io/badge/build-Maven-C71A36)

**Talk and Defuse** is a bomb defusal game built with JavaFX. A ticking bomb sits on your screen, covered in puzzle modules that can only be solved by following the rules of a defusal manual. Read the bomb, communicate what you see, apply the rules, and cut, press, or tap the right thing before the timer runs out.

> *"Your partner's life is in your words."* — the tagline on the game's Main Menu.

---

## Table of Contents

- [Overview](#overview)
- [Features](#features)
- [Game Modules](#game-modules)
- [Gameplay Instructions](#gameplay-instructions)
- [Technology Stack](#technology-stack)
- [Project Structure](#project-structure)
- [Requirements](#requirements)
- [Installation and Setup](#installation-and-setup)
- [How to Run](#how-to-run)
- [Audio and Assets](#audio-and-assets)
- [Development Notes](#development-notes)
- [Authors / Contributors](#authors--contributors)

---

## Overview

Every round puts you in front of a single bomb with a 7-minute countdown. The bomb carries **four puzzle modules**, drawn at random from six types, and a small information panel (serial number, batteries, indicators, ports). Each module follows its own set of rules, and many of those rules depend on the information printed on the bomb.

The game is built around communication: one person can describe the bomb while another reads the rules, or a single player can switch between both roles. Either way, the pressure comes from the same place:

- **Time** is limited and gets shorter with every mistake, because the clock speeds up after each strike.
- **Mistakes** are punished. Three strikes and the bomb explodes.
- **Every round is different.** Module types, their positions on the panel, and all puzzle data are randomized for each new game.

---

## Features

| Area | What is implemented |
|---|---|
| **Main Menu** | Logo, START button (image-based with normal and hover states), HISTORY button. |
| **Bomb Panel** | Single panel with a central countdown timer, four module slots, and a bomb information panel. The layout scales with the window. |
| **Random bombs** | Each game generates a new serial number, batteries, indicators, and ports, and picks four distinct module types in random slots. |
| **Countdown timer** | 7:00 (420 seconds) per game, displayed as `mm:ss`. |
| **Strike system** | Maximum of 3 strikes. Each strike flashes the module red, lights a strike icon, and speeds up the timer. |
| **Six puzzle modules** | Wires, The Button, Simon Says, Morse Code, Symbols, and Memory. |
| **Win / lose conditions** | Win by solving all four modules. Lose by reaching 3 strikes or running out of time. |
| **Result Screen** | Outcome title, time remaining, strikes, modules solved, module names, and PLAY AGAIN / HISTORY / MAIN MENU buttons. |
| **Mission History** | Every finished game is saved to a text file. The history page lists games (newest first) with a summary of total games, wins, losses, and best remaining time, plus a two-step CLEAR HISTORY. |
| **Audio** | Looping menu background music and sound effects for interactions, strikes, solved modules, defusal, and explosion, all routed through `SoundManager`. |
| **Window handling** | 1280×720 default window, 960×540 minimum, `F11` toggles full screen. All screens scale proportionally. |

---

## Game Modules

Each game uses **four of the six** modules below. Module types never repeat within a game. Solved modules show a green LED in the top-right corner of the module. A wrong action on any module adds a strike.

> **Note:** The game does not include an in-app manual. The rules below are what the code enforces, and they are the "manual" a partner would read out to the person looking at the bomb.

### Wires

- **Goal:** Cut the correct wire(s).
- **Interaction:** Click a wire to cut it. A cut wire cannot be cut again.
- **Setup:** 3, 4, or 6 wires, each red, blue, yellow, white, or black. Wires are counted from the top.
- **Solved when:** All required wires are cut.
- **Mistake:** Cutting a wire that is not required gives a strike.

Rules are checked in order; the first one that matches applies. "Odd" refers to the **last digit of the serial number**.

| Wires | Rules (first match wins) |
|---|---|
| **3** | No red wire → cut the 2nd wire. <br>Last wire is white → cut the last wire. <br>More than one blue wire → cut the last blue wire. <br>Otherwise → cut the 1st wire. |
| **4** | More than one red wire **and** serial last digit is odd → cut the last red wire. <br>Last wire is yellow **and** no red wires → cut the 1st wire. <br>Exactly one blue wire → cut the 1st wire. <br>More than one yellow wire → cut the 4th wire. <br>Otherwise → cut all four wires. |
| **6** | No yellow wire **and** serial last digit is odd → cut the 2nd and 3rd wires. <br>Exactly one yellow wire **and** more than one white wire → cut the 4th wire. <br>No red wire → cut the 6th wire. <br>Exactly three blue wires → cut the first two blue wires. <br>Otherwise → cut the 2nd and 4th wires. |

### The Button

- **Goal:** Press the button in the way the rules require.
- **Interaction:** The button reacts to mouse press **and** release. A strip LED lights up in a color while the button is held.
- **Setup:** Button color (red, blue, yellow, white), button label (`ABORT`, `DETONATE`, `HOLD`, `DON'T`), and a strip LED color (blue, red, yellow, green).
- **Mistake:** Any wrongly timed or wrongly executed press gives a strike.

Required action (first match wins):

| Condition | Action |
|---|---|
| Blue button labeled `ABORT` | Hold |
| Label `DETONATE` | Double tap |
| White button **and** the `CAR` indicator is lit | Hold |
| Label `DON'T` | Hold |
| Yellow button | Hold |
| Red button labeled `HOLD` | Tap |
| Anything else | Hold |

How each action is judged:

- **Tap:** press and release within 0.5 seconds. Solved immediately.
- **Double tap:** two quick taps (each within 0.5 s), with the second release at most 0.8 s after the first release. The first tap only registers progress.
- **Hold:** press for longer than 0.5 s, then release while the countdown timer **contains a specific digit** that depends on the strip color. Releasing too quickly or on the wrong digit gives a strike.

| Strip color | Release when the timer shows the digit |
|---|---|
| Blue | 4 |
| Red | 1 |
| Yellow | 5 |
| Green | 3 |

### Simon Says

- **Goal:** Repeat a flashing color sequence, but with **different colors** than the ones that flash.
- **Interaction:** Click the colored quadrants (red top-left, blue top-right, yellow bottom-left, green bottom-right). Input is ignored while the sequence is flashing.
- **Setup:** 3 stages. The sequence has 3 flashes in stage 1, then 4, then 5. The sequence replays automatically after a pause, after a strike, and when a new stage begins. Small LEDs in the header show completed stages.
- **Rule:** For each flash, press the mapped color from the table below. The table depends on whether the serial number **contains a vowel (A, E, I, O, U)** and on the **current number of strikes**.
- **Solved when:** All three stages are entered correctly.
- **Mistake:** A wrong press gives a strike, and you must re-enter the current stage's sequence from the beginning.

**Serial number contains a vowel**

| Strikes | Red → | Blue → | Green → | Yellow → |
|---|---|---|---|---|
| 0 | Blue | Red | Yellow | Green |
| 1 | Yellow | Green | Blue | Red |
| 2 | Green | Red | Yellow | Blue |

**Serial number has no vowel**

| Strikes | Red → | Blue → | Green → | Yellow → |
|---|---|---|---|---|
| 0 | Blue | Yellow | Green | Red |
| 1 | Red | Blue | Yellow | Green |
| 2 | Yellow | Green | Blue | Red |

### Morse Code

- **Goal:** Decode a blinking word and tune the radio to its frequency.
- **Interaction:** The lamp repeats a word in Morse code. Use the **left/right arrows** to change the frequency (it wraps around at both ends), then press **TX** (transmit).
- **Solved when:** The selected frequency matches the blinked word.
- **Mistake:** Transmitting the wrong frequency gives a strike. You can try again.

| Word | Frequency (MHz) | Word | Frequency (MHz) |
|---|---|---|---|
| shell | 3.505 | flick | 3.555 |
| halls | 3.515 | bombs | 3.565 |
| slick | 3.522 | break | 3.572 |
| trick | 3.532 | brick | 3.575 |
| boxes | 3.535 | steak | 3.582 |
| leaks | 3.542 | sting | 3.592 |

Timing: a dot is 1 unit, a dash is 3 units, the gap between symbols is 1 unit, between letters 3 units, and the pause before the word repeats is 7 units (1 unit = 300 ms).

### Symbols

- **Goal:** Press four symbols in the correct order.
- **Interaction:** Click the symbol tiles in a 2×2 grid. A correct tile lights up cyan and cannot be pressed again.
- **Setup:** The four symbols come from **one column** of a 6-column, 7-row symbol table. The correct order is the order those symbols appear in that column, **top to bottom**. The tile positions on screen are shuffled.
- **Solved when:** All four symbols are pressed in order.
- **Mistake:** Pressing a symbol out of order gives a strike.

> The symbol table itself is not displayed in the game. Symbols are identified by column and row (image files `sy03_cXX_rYY.png`).

### Memory

- **Goal:** Complete 5 stages by pressing the button the rules point to.
- **Interaction:** A display shows a number from 1 to 4, above four buttons labeled 1–4 in shuffled order. Click a button. Positions are counted from the left (1–4). Header LEDs show completed stages.
- **Solved when:** All 5 stages are completed.
- **Mistake:** A wrong press gives a strike **and sends you back to stage 1** with a new display.

| Stage | Display 1 | Display 2 | Display 3 | Display 4 |
|---|---|---|---|---|
| **1** | Position 2 | Position 2 | Position 3 | Position 4 |
| **2** | Button labeled 4 | Same position as stage 1 | Position 1 | Same position as stage 1 |
| **3** | Same label as pressed in stage 2 | Same label as pressed in stage 1 | Position 3 | Button labeled 4 |
| **4** | Same position as stage 1 | Position 1 | Same position as stage 2 | Same position as stage 2 |
| **5** | Same label as pressed in stage 1 | Same label as pressed in stage 2 | Same label as pressed in stage 4 | Same label as pressed in stage 3 |

---

## Gameplay Instructions

1. **Open the game.** Launch it with Maven (see [How to Run](#how-to-run)). The Main Menu appears and the menu music starts.
2. **Start a game.** Click **START** (or press `Enter`). The bomb panel opens and the countdown begins once the panel is displayed. Use `F11` to toggle full screen.
3. **Read the bomb.** The information panel in the bottom-left shows:
   - the **serial number** (five random letters/digits followed by a final digit),
   - the **batteries** (AA and D, shown with their images, plus a count),
   - the **indicators** (labels with a lit or unlit LED),
   - the **ports** present on the bomb,
   - three **strike icons**, and
   - a **solved counter** (for example `2/4`).
4. **Solve the modules.** Four modules appear around the timer. Work through them in any order, using the [module rules](#game-modules). The rules often refer to the serial number, indicators, strikes, or the timer.
5. **Avoid strikes.** Every wrong action adds a strike. After the 1st strike the clock runs faster, and after the 2nd faster still:

   | Strikes | Length of one in-game second |
   |---|---|
   | 0 | 1000 ms |
   | 1 | 800 ms |
   | 2 | 667 ms |

6. **Beat the clock.** The timer starts at 07:00. Solving a module lights its green LED and updates the solved counter.
7. **Win or lose.**
   - **Win:** All four modules solved → **BOMB DEFUSED**.
   - **Lose:** 3 strikes → **BOMB EXPLODED**, or the timer reaches zero → **TIME'S UP**.

   After a short pause (about 1.2 seconds), the Result Screen shows your result. From there you can **PLAY AGAIN**, open **HISTORY**, or return to the **MAIN MENU**.

---

## Technology Stack

| Technology | Version / Details | Purpose |
|---|---|---|
| Java | 21 (`maven.compiler.release`) | Language and runtime |
| JavaFX Controls | 21.0.2 | UI toolkit (also brings in JavaFX Graphics and Base) |
| JavaFX Media | 21.0.2 | `AudioClip` for sound effects, `MediaPlayer` for background music |
| Apache Maven | Build tool | Compile and run |
| `maven-compiler-plugin` | 3.13.0 | Compilation |
| `javafx-maven-plugin` | 0.0.8 | Running the app with `mvn javafx:run` |
| CSS | JavaFX CSS | Styling of menu, panel, result and history screens |

The project is built with the classpath (no `module-info.java`). Source code lives in `src/` (configured as the Maven `sourceDirectory`), and resources (`png`, `jpg`, `jpeg`, `css`, `wav`, `mp3`) are also taken from `src/`.

---

## Project Structure

```text
TalkAndDefuse/
├── pom.xml
├── README.md
└── src/
    └── com/
        └── game/
            ├── main/          Main.java
            ├── core/          Bomb, GameController, GameSession, TimeController, SoundManager
            ├── modules/       Module logic: GameModule, AbstractModule, ActionResult, ModuleType,
            │                  ModuleFactory, WireModule, ButtonModule, SimonSaysModule,
            │                  MorseModule, SymbolsModule, MemoryModule
            ├── ui/            GameFrame, MainMenuView, BombPanelView, BombInfoView, ResultView,
            │   │              HistoryView, PanelLayout, ScaledCanvas, CoverImageView,
            │   │              Resources, ResourceNotFoundException, ErrorDialog
            │   └── modules/   ModuleView, ModuleViewFactory and one view per module
            ├── storage/       GameRecord, GameHistoryRepository, HistoryStats
            ├── css/           game-style, main-menu, bomb-panel, result, history (.css)
            ├── image/         backgrounds/, logo/, icons/, modules/ (referenced by Resources.java)
            └── sound/         bgm_menu.mp3 and sound effect .wav files (used by SoundManager)
```

| Package | Responsibility |
|---|---|
| `com.game.main` | Application entry point (`Main extends Application`). |
| `com.game.core` | Game state and flow: `Bomb` (serial, batteries, indicators, ports, strikes), `GameController` (session setup, win/lose), `GameSession` (result data), `TimeController` (countdown), `SoundManager` (audio). |
| `com.game.modules` | Puzzle logic, with no UI code. Every module extends `AbstractModule` and reports results as `ActionResult` (`IGNORED`, `PROGRESS`, `STRIKE`, `SOLVED`). `ModuleFactory` picks and creates modules. |
| `com.game.ui` | Screens, the scaling canvas, and resource loading. |
| `com.game.ui.modules` | One JavaFX view per module, built on `ModuleView`. |
| `com.game.storage` | Reading and writing mission history. |
| `com.game.css` | Stylesheets. |
| `com.game.image`, `com.game.sound` | Image and audio assets. |

---

## Requirements

- **JDK 21 or newer.** The project sets `maven.compiler.release` to 21.
- **Apache Maven 3.6.3 or newer** (the minimum required by `maven-compiler-plugin` 3.13.0).
- **Internet access on the first build**, so Maven can download dependencies and the JavaFX artifacts for your platform.
- **A desktop environment with a display and audio output.** JavaFX 21 supports Windows, macOS, and Linux; Maven selects the matching JavaFX artifacts automatically.

---

## Installation and Setup

```bash
# 1. Clone the repository (replace with your repository URL)
git clone <repository-url>

# 2. Enter the project folder
cd <project-folder>

# 3. Check that Java and Maven are available
java -version
mvn -version

# 4. Compile the project
mvn clean compile
```

The `java -version` output should report version 21 or newer.

---

## How to Run

Run the game from the project root (the folder containing `pom.xml`):

```bash
mvn javafx:run
```

This uses `javafx-maven-plugin`, which is configured in `pom.xml` with the main class:

```text
com.game.main.Main
```

Mission history is saved to `data/history.txt`, **relative to the folder you run the game from**. Starting the game from the project root keeps the file inside the project folder. The folder and file are created automatically.

---

## Audio and Assets

All assets are loaded from the classpath through `com.game.ui.Resources`, which is the single place where resource paths are defined. Images are cached after loading. If an image or stylesheet cannot be found, the game shows an error dialog instead of crashing silently.

### Images

| Location | Used for |
|---|---|
| `image/backgrounds/` | Main Menu background, Main Bomb Panel (`b01_main_bomb_panel.png`), and Result Screen backgrounds (success and failed). |
| `image/logo/` | The "TALK AND DEFUSE" logo on the Main Menu. |
| `image/icons/` | Back arrow, strike cross, START button (`u10_start_button_normal` / `u10_start_button_hover`), and battery images `u11_bat_aa.png` and `u11_bat_d.png`. |
| `image/modules/<module>/` | Artwork for each module: wires and cut wires, wire connector (`w08_connector.png`), button and LED images, Simon Says quadrants and illumination, Morse display, lamp, dial, and TX button, Symbols tile, glyphs and highlight, and Memory display and number buttons. |

The battery images on the info panel come directly from the Bomb data: one image per battery, AA first and then D.

### Audio

Audio is played through `SoundManager` using JavaFX Media. If a file is missing or cannot be decoded, a message is printed to the console and the game keeps running without that sound.

| File | Type | Used when |
|---|---|---|
| `bgm_menu.mp3` | Background music (looped, volume 0.4) | On the Main Menu. It stops when a game starts and resumes when you return to the menu. |
| `press.wav` | Sound effect | A JavaFX button is clicked; a correct press in Simon Says, Memory, and Symbols; pressing The Button and the Morse TX button. |
| `cutwire.wav` | Sound effect | A wire is cut. |
| `beep.wav` | Sound effect | Each flash of the Simon Says sequence; the Morse frequency arrows. |
| `strike.wav` | Sound effect | A strike is received (the third strike plays only the explosion). |
| `solved.wav` | Sound effect | A module is solved (the last module plays only the defuse sound). |
| `defuse.wav` | Sound effect | The bomb is defused. |
| `explosion.wav` | Sound effect | The bomb explodes or time runs out. |

---

## Development Notes

The code follows a layered structure with a clear split between game logic and presentation.

- **Logic never touches the UI.** Classes in `modules` and `core` contain no JavaFX UI code (the countdown uses a JavaFX `Timeline`, so its callbacks always run on the JavaFX Application Thread).
- **Modules share one contract.** `GameModule` and `AbstractModule` give every module the same lifecycle: generate a puzzle, accept actions, report `ActionResult`, mark solved once, and trigger strikes on the `Bomb`.
- **Factory-based setup.** `ModuleFactory` chooses four distinct types per session and creates them with the shared `Bomb` and `Random`.
- **Views are built from fixed coordinates.** `PanelLayout` defines the module slots, timer slot, and info panel inside the 1586×992 panel image. `ScaledCanvas` scales that canvas to the window, so positions stay accurate at any size. `CoverImageView` fills the window with background images on the menu, result, and history screens.
- **One window, one scene.** `GameFrame` owns the `Stage` and `Scene`, switches screens by replacing the scene root, connects `GameController` callbacks (strike, module solved, game ended), saves history, and starts and stops background music.
- **Callback-driven events.** `GameController` notifies the UI of ticks, strikes, solved modules, and the end of the game. `BombPanelView` handles strike and solved feedback, and `GameFrame` handles the final outcome.
- **Resources in one place.** `Resources` holds every asset path, so renaming a file only needs a change there.
- **Persistence.** `GameHistoryRepository` appends one pipe-separated line per game to `data/history.txt` and skips malformed lines when reading.

---

## Authors / Contributors

| No. | Name | Student ID |
|---|---|---|
| 1 | Muhammad Regan Azfar Azizan | L0125054 |
| 2 | Nesya Saphira Ramadhani | L0125058 |
| 3 | Pandu Jatu Pradityo | L0125111 |
