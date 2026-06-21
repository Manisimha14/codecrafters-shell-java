# 🚀 CodeCrafters Shell - Stage 3 (Quoting)

## 📖 Complete Revision Notes

> **Project:** Build Your Own Shell (Java)
> **Stage:** Quoting & Escaping
> **Goal:** Learn how a real shell parses commands before execution.

---

# 🎯 Big Picture

Before Stage 3, the shell simply split input using spaces.

```
echo hello world

↓

["echo", "hello", "world"]
```

But what about

```
echo "hello world"
```

A simple `split(" ")` gives

```
["echo","\"hello","world\""]
```

❌ Completely wrong.

A shell **cannot** split by spaces.

Instead it must read **one character at a time**.

---

# 🧠 Biggest Realization

A shell parser is **NOT**

```
Split by spaces.
```

It is

```
Read Character

↓

Know Current State

↓

Decide Meaning

↓

Build Arguments
```

The same character means different things depending on where you are.

Example

```
Space
```

Outside quotes

```
New Argument
```

Inside quotes

```
Literal Space
```

---

# 📌 Parser Architecture

The parser reads one character at a time.

```
Input

↓

Character

↓

Parser State

↓

Action

↓

Next Character
```

---

# 🏗 Parser States

Initially the parser only had

```
NORMAL
```

After this stage

```
NORMAL

↓

SINGLE QUOTE

↓

DOUBLE QUOTE

↓

ESCAPING
```

Think of it like a finite state machine.

---

# ⭐ Stage 3.1 — Single Quotes

Single quotes disable **every special character**.

Example

```
echo 'hello    world'
```

Output

```
hello    world
```

Multiple spaces remain.

---

### Parser Rule

```
'

↓

Toggle

insideSingleQuote
```

Code

```java
if(ch=='\'' && !insideDoubleQuote){
    insideSingleQuote=!insideSingleQuote;
}
```

---

### Spaces

Outside quotes

```
space

↓

New Argument
```

Inside quotes

```
space

↓

Append Space
```

---

### Concatenation

```
'hello''world'

↓

helloworld
```

The parser never finished the argument because no separator existed.

---

# ⭐ Stage 3.2 — Double Quotes

Double quotes behave similarly.

Example

```
echo "hello world"
```

↓

```
hello world
```

---

### Difference

Inside

```
"
```

the

```
'
```

character becomes ordinary text.

Example

```
echo "shell's test"
```

↓

```
shell's test
```

---

Parser

```java
if(ch=='"' && !insideSingleQuote){
    insideDoubleQuote=!insideDoubleQuote;
}
```

---

# ⭐ Stage 3.3 — Backslashes Outside Quotes

Outside quotes

```
\
```

escapes

**ANY**

next character.

Example

```
hello\ world
```

↓

```
hello world
```

---

Parser Idea

```
\

↓

Remember

"The next character is literal."
```

---

Variable

```java
boolean escaping=false;
```

---

Logic

```java
if(escaping){

    append(ch);

    escaping=false;
}
```

---

Starting Escape

```java
if(ch=='\\'
 && !insideSingleQuote
 && !insideDoubleQuote){

    escaping=true;
}
```

---

### Example

```
echo hello\\world
```

↓

```
hello\world
```

---

### Example

```
echo test\nexample
```

↓

```
testnexample
```

Notice

The shell does **NOT**

convert

```
\n
```

into a newline.

It simply removes the backslash.

---

# ⭐ Stage 3.4 — Backslashes Inside Double Quotes

Inside

```
"
```

backslash works differently.

Only

```
\\

\"
```

are special.

Everything else keeps the backslash.

---

Example

```
echo "A \\ test"
```

↓

```
A \ test
```

---

Example

```
echo "A \" test"
```

↓

```
A " test
```

---

Example

```
echo "hello\n"
```

↓

```
hello\n
```

Backslash remains because

```
n
```

is not escapable in this stage.

---

Parser

```
Inside Double Quote?

↓

Backslash?

↓

Look Ahead

↓

Next Character

Is

"

or

\

?

↓

Escape

↓

Otherwise

Append '\'
```

---

# ⭐ Stage 3.5 — Quoted Executables

Biggest realization

Nothing changes in execution.

Only parsing changes.

Input

```
"my program" file.txt
```

Parser

↓

```
[
"my program",
"file.txt"
]
```

Then

```
cmd

↓

my program
```

PATH search

↓

```
/usr/bin/my program
```

Exactly like any other executable.

---

# ⭐ Why parseCommand() became everything

Initially

```
command.startsWith()

command.substring()

command.split()
```

After Stage 3

Everything comes from

```java
List<String> parts=parseCommand(command);
```

Then

```java
String cmd=parts.get(0);
```

Everything else uses

```
parts
```

No more

```
split()

substring()

startsWith()
```

---

# ⭐ Parser Priority

```
Read Character

↓

Already Escaping?

↓

YES

Append Literally

↓

NO

↓

Backslash?

↓

Single Quote?

↓

Double Quote?

↓

Whitespace?

↓

Append Character
```

Order matters.

---

# ⭐ State Diagram

```
                   NORMAL

              /      |       \

             /       |        \

            /        |         \

          '          "          \

         ▼          ▼           ▼

 SINGLE QUOTE   DOUBLE QUOTE   ESCAPE

      ▲             ▲            │

      └─────────────┴────────────┘

             Return To NORMAL
```

---

# ⭐ Evolution of parseCommand()

Stage 1

```
split(" ")
```

↓

Stage 2

```
Character Parser
```

↓

Stage 3

```
Finite State Machine
```

The parser became state-driven.

---

# ⭐ Common Mistakes I Made

## ❌ Using split()

```
command.split(" ")
```

Completely fails for quoted strings.

---

## ❌ Using substring()

```
substring(5)
```

Instead of using parsed arguments.

---

## ❌ Using startsWith()

Instead of

```
cmd.equals(...)
```

---

## ❌ Parsing Multiple Times

Wrong

```java
parseCommand(command);

...

parseCommand(command);
```

Correct

```java
List<String> parts=parseCommand(command);
```

Parse once.

Reuse everywhere.

---

## ❌ Forgetting Empty Input

Always

```java
if(parts.isEmpty())
    continue;
```

Otherwise

```
parts.get(0)
```

throws an exception.

---

## ❌ Variable Shadowing

Wrong

```java
String cmd=parts.get(0);

...

String cmd=...
```

Use another name like

```
search
```

---

# ⭐ Important Concepts Learned

## StringBuilder

Efficiently builds the current argument.

---

## List<String>

Stores parsed arguments.

---

## Character.isWhitespace()

Separates arguments only outside quotes.

---

## Escape Character

Applies to only the next character.

---

## Look Ahead

```
command.charAt(i+1)
```

Used to decide whether

```
\"
```

or

```
\\
```

should be escaped.

---

# ⭐ Time Complexity

Every character is visited exactly once.

```
Time

O(n)
```

```
Space

O(n)
```

---

# ⭐ Final Execution Flow

```
Read Input

↓

parseCommand()

↓

List<String>

↓

Empty?

↓

cmd = parts.get(0)

↓

Builtin?

├── echo
├── pwd
├── cd
├── type
└── External

↓

PATH Search

↓

Runtime.exec(parts.toArray())

↓

Wait

↓

Prompt Again
```

---

# 🎯 Biggest Takeaways

1. A shell is **not** built using `split(" ")`.
2. Parsing is character-by-character.
3. The meaning of a character depends on the current parser state.
4. Quotes are parser syntax—they are not part of the final arguments.
5. Backslashes change meaning depending on the current state.
6. Parse **once**, execute many.
7. `parseCommand()` became the heart of the shell.
8. Every future shell feature (variables, pipes, redirection) builds on this parser.

---

# ✅ Stage 3 Checklist

* [x] Single Quotes
* [x] Double Quotes
* [x] Quoted Concatenation
* [x] Escaped Spaces
* [x] Escaped Quotes
* [x] Escaped Backslashes
* [x] Backslashes in Double Quotes
* [x] Quoted Executable Names
* [x] Unified Character-by-Character Parser
* [x] Parser-Driven Command Execution

---

# 🌟 Final Realization

**A shell is two major components:**

```
        User Input
             │
             ▼
        ┌───────────┐
        │  Parser   │
        └───────────┘
             │
      List<String>
             │
             ▼
        ┌───────────┐
        │ Executor  │
        └───────────┘
             │
             ▼
      Builtin / External
```

The **Parser understands the command**, while the **Executor runs it**.

Everything you've implemented in Stage 3 is about teaching the parser to understand increasingly complex command lines—the same fundamental idea used in real shells like Bash and Zsh.
