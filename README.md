# TermuC

[![release](https://img.shields.io/github/release/RainbowC0/TermuC.svg)](https://github.com/RainbowC0/TermuC/releases/) [![license](https://img.shields.io/github/license/RainbowC0/TermuC.svg)](https://github.com/RainbowC0/TermuC/blob/master/LICENSE.md) ![CI](https://github.com/RainbowC0/TermuC/actions/workflows/build-debug.yml/badge.svg?event=push)

[中文 README](./README_zh.md)

TermuC is a simple C/C++ IDE backed on Termux. Based on [MrIkso/CodeEditor](//github.com/MrIkso/CodeEditor)

> **About this fork.** This is an experimental fork of [RainbowC0/TermuC](https://github.com/RainbowC0/TermuC) that adds more languages, editor themes and faster completion. The additions were written with the help of an AI assistant (Claude) and are licensed under the same GPL-3.0 license as the original. All credit for TermuC goes to its author.

## New in this fork

### Languages

| Language | Highlighting | Completion | Run button | Language server |
|----------|--------------|------------|------------|-----------------|
| C / C++ | yes | clangd | build / run | `clangd` |
| Python (`.py`) | yes | built-in + server | `python` | `pylsp` |
| Java (`.java`) | yes | built-in | `java File.java` | - |
| Rust (`.rs`) | yes | built-in | `cargo run` if there is a `Cargo.toml`, otherwise `rustc` | - |
| Ruby (`.rb`) | yes | built-in | `ruby` | - |

Install the tools you need inside Termux:

```sh
pkg install python openjdk-17 rust ruby
```

Functions, classes, variables, built-ins and decorators get their own colors in Python, Rust and Ruby, and functions/variables in C-like languages.

### Themes

Visual Studio, VS Code, Code::Blocks (light and dark), Atom One (dark and light), Dracula, Monokai, Nord, Tokyo Night, Gruvbox, Solarized Dark, GitHub Light, Hacker Green, Hacker Amber and Midnight Ocean. Choose one in the settings.

### Icons

File and folder icons come from [Material Icon Theme](https://github.com/material-extensions/vscode-material-icon-theme) (MIT license, copyright Material Extensions). The license text is in `LICENSES/material-icon-theme-LICENSE.txt`.

### Completion

Built-in suggestions appear instantly (keywords, built-ins, common modules and methods). When a language server is running, its answer is requested once per word and then filtered locally while you keep typing.

[<img src="https://fdroid.gitlab.io/artwork/badge/get-it-on.png"
    alt="Get it on F-Droid"
    height="80">](https://f-droid.org/packages/cn.rbc.termuc)

## Download

- Artifacts in [Github Actions](//github.com/RainbowC0/TermuC/actions)
- [F-Droid](//f-droid.org/packages/cn.rbc.termuc)

## Screenshot

![1](fastlane/metadata/android/en-US/images/phoneScreenshots/1.jpg)

## Technology

This app uses `com.termux.RUN_COMMAND` to call Termux to run command, and run `clangd` language server with `netcat`, which builds an insistent I/O channel, offering functions as diagnosing and compilation.

## Python support (pylsp)

`.py` files are served by the [python-lsp-server](https://github.com/python-lsp/python-lsp-server) the same way C/C++ files are served by `clangd`: it is started in Termux through `netcat` on **port + 2** of the configured server port (default `48457`; `48456` is reserved for the GDB debug connection), so all servers can run at the same time. Install it in Termux once:

```sh
pkg install python
pip install "python-lsp-server[pyflakes,pycodestyle,autopep8,rope]"
# if pip refuses (externally-managed-environment):
pip install --break-system-packages "python-lsp-server[pyflakes,pycodestyle,autopep8,rope]"
```

Completion, signature help, diagnostics, goto definition, highlighting of the symbol under the cursor and formatting (autopep8/yapf) come from `pylsp`; symbol renaming needs the `rope` extra. If `pylsp` is not installed or stops, the built-in word completion is used for Python files again.

## Features

- [x] Highlighting
- [x] Autocompletion
- [x] Formatting
- [x] Diagnosing
- [x] Compile flags
- [x] Dark mode
- [x] Debugging
- [x] Project management
- [x] Code action
- [x] Semantic highlighting
- [x] Goto definition
- [x] Symbol renaming
- [ ] Workspace

## Wiki

- [*Setup* (Critical)](//github.com/RainbowC0/TermuC/wiki/Setup)
- [Usage](//github.com/RainbowC0/TermuC/wiki/Usage)
