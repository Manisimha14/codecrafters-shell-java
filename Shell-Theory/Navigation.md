# 🚀 CodeCrafters Shell — Stage 2: Navigation (`pwd` & `cd`)

> **Language:** Java
> **Concepts Learned:** Current Working Directory (CWD), Absolute Paths, Relative Paths, Home Directory (`~`), Canonical Paths, File System Navigation

---

# 🎯 Stage Goal

In this stage, the shell learns **navigation**.

Until now, our shell could:

* execute built-in commands
* execute external programs

Now it must **remember where it is** inside the file system.

Think of the shell like a person walking through folders.

```
/
│
├── home
│    └── mani
│         ├── Projects
│         └── Downloads
│
└── usr
     └── bin
```

The shell must always know

> **"Where am I currently standing?"**

That place is called the **Current Working Directory (CWD).**

---

# 🌍 What is the Current Working Directory?

Every process running in Linux has its own **Current Working Directory**.

Example

```
Current Directory

↓

/home/mani/Projects
```

If we execute

```bash
pwd
```

Output

```
/home/mani/Projects
```

Every relative path is calculated from this directory.

---

# 🧠 Biggest Realisation #1

Initially I thought Java itself would change directories.

Something like

```java
System.setProperty("user.dir", "/usr/bin");
```

or

```java
File.setCurrentDirectory(...)
```

❌ Such APIs do not exist.

---

Instead,

**my shell must maintain its own current directory.**

```java
String currentDirectory =
        System.getProperty("user.dir");
```

This variable becomes

```
My Shell's Memory

↓

Current Directory
```

---

# 📌 pwd Builtin

The easiest builtin.

```java
System.out.println(currentDirectory);
```

## Intuition

The shell is simply answering

> "Where am I?"

No file searching.

No PATH lookup.

No Runtime.

Just print the remembered directory.

---

# 🗂 Understanding cd

Suppose

```
Current Directory

↓

/home/mani
```

User types

```bash
cd /usr/bin
```

The shell should now remember

```
Current Directory

↓

/usr/bin
```

From this point onwards,

```bash
pwd
```

must print

```
/usr/bin
```

---

# 🧠 Biggest Realisation #2

`cd` **does not print anything.**

It only changes the shell's internal state.

Think

```
Before

↓

Current Directory

/home/mani

↓

cd /usr/bin

↓

After

Current Directory

/usr/bin
```

---

# 🌍 Absolute Paths

Absolute paths always begin with

```
/
```

Example

```bash
cd /usr/bin
```

Java

```java
File file =
new File(path);
```

---

# 🌿 Relative Paths

Suppose

```
Current Directory

↓

/home/mani/projects
```

Now

```bash
cd src
```

actually means

```
/home/mani/projects/src
```

This is why we use

```java
File file =
new File(currentDirectory, path);
```

instead of

```java
new File(path);
```

---

# 🧠 Biggest Realisation #3

Relative paths are **never absolute.**

They are always interpreted

**relative to the current directory.**

```
Current Directory

↓

/home/mani/projects

↓

cd images

↓

/home/mani/projects/images
```

---

# 📂 Java File Constructor

One of the most useful constructors

```java
File file =
new File(parent, child);
```

Example

```java
new File(
"/home/mani",
"Downloads"
)
```

becomes

```
/home/mani/Downloads
```

---

# 🧠 Biggest Realisation #4

The File object

```java
new File(...)
```

does **NOT**

create a file.

It simply represents

```
A Path
```

Think

```
File Object

↓

"Pointer"

↓

File System
```

---

# 📂 File Methods Learned

## exists()

```java
file.exists()
```

Checks whether

```
Path exists?
```

---

## isDirectory()

```java
file.isDirectory()
```

Checks

```
Folder?

YES

or

NO
```

Unlike

```java
isFile()
```

which we used in Stage 1.

---

# 📂 getCanonicalPath()

One of the most important methods.

Suppose

```
Current Directory

↓

/home/mani/projects
```

User types

```bash
cd ..
```

Without Canonical Path

```
/home/mani/projects/..
```

Not very useful.

With

```java
file.getCanonicalPath()
```

Java simplifies it

↓

```
/home/mani
```

---

Another example

```
./src

↓

/home/mani/projects/src
```

Everything is normalized.

---

# 🧠 Biggest Realisation #5

Canonical Path removes

* `..`
* `.`
* duplicate separators

and gives the **real absolute path**.

---

# 🏠 HOME Environment Variable

Linux stores

```
HOME=/home/mani
```

Java reads it

```java
System.getenv("HOME");
```

Suppose

```
HOME

↓

/home/mani
```

User

```bash
cd ~
```

Shell converts

```
~

↓

/home/mani
```

before doing anything else.

---

# ❌ Mistake I Made #1

I wrote

```java
if(path.equals("~")){
    currentDirectory =
        System.getenv("HOME");
}
```

This is wrong.

Why?

Because

```
path

↓

~

still remained

~
```

Later Java executed

```
new File(
currentDirectory,
"~"
)
```

↓

```
/home/mani/~
```

which does not exist.

---

## ✅ Correct

```java
if(path.equals("~")){
    path = System.getenv("HOME");
}
```

Now

```
~

↓

/home/mani
```

Everything works.

---

# ❌ Mistake I Made #2

Initially

```java
startsWith("cd")
```

This matches

```
cdabc
```

which is NOT a cd command.

Correct

```java
startsWith("cd ")
```

---

# ❌ Mistake I Made #3

Forgot to update

```bash
type pwd
```

The tester expected

```
pwd is a shell builtin
```

but I searched PATH.

Lesson

Every new builtin must be added in

```
type
```

also.

---

# ❌ Mistake I Made #4

Forgot

```
type cd
```

Same issue.

Always update

```java
if(cmd.equals(...))
```

whenever a builtin is added.

---

# 🧠 Biggest Realisation #6

Builtins have **two responsibilities**

1. Execute

```
pwd

↓

Print Directory
```

2. Identify

```
type pwd

↓

pwd is a shell builtin
```

Missing either one causes tests to fail.

---

# 🌍 Navigation Flow

```
User

↓

cd ../Downloads

↓

Extract Path

↓

Relative?

↓

YES

↓

Combine with Current Directory

↓

Canonical Path

↓

Exists?

↓

YES

↓

Update Current Directory

↓

pwd

↓

Print New Directory
```

---

# APIs Learned

## Current Working Directory

```java
System.getProperty("user.dir")
```

Reads the JVM's starting working directory.

---

## Environment Variables

```java
System.getenv("HOME")
```

Returns the HOME directory.

---

## File

```java
new File(parent, child)
```

Represents a path.

---

## exists()

Checks path existence.

---

## isDirectory()

Checks folder.

---

## getCanonicalPath()

Normalizes

* `.`
* `..`

and returns the real absolute path.

---

# Stage 2 Checklist

* ✅ Implemented `pwd`
* ✅ Implemented `cd`
* ✅ Supported absolute paths
* ✅ Supported relative paths
* ✅ Supported `.`
* ✅ Supported `..`
* ✅ Supported subdirectories
* ✅ Supported `~`
* ✅ Added `pwd` to `type`
* ✅ Added `cd` to `type`
* ✅ Learned Canonical Paths
* ✅ Learned HOME environment variable

---

# Biggest Takeaways

## Stage 1

The shell learned

> **How to execute programs.**

---

## Stage 2

The shell learned

> **How to navigate the filesystem.**

The shell now remembers where it is, resolves relative paths, understands the user's home directory, and updates its internal state as the user moves through the filesystem.

This is the foundation for building a real Unix-like shell.
