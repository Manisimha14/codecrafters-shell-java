# CodeCrafters Shell (Stage 1) - My Learning Notes

> **Project:** Build Your Own Shell in Java
> **Language:** Java
> **Objective:** Build a shell from scratch while understanding how operating systems execute commands.

---

# Mistakes I Made

## 1. Comparing Strings using `==`

### ❌ Wrong

```java
if(command == "exit")
```

### ✅ Correct

```java
if(command.equals("exit"))
```

### Why?

* `==` compares **memory addresses (references)**.
* `.equals()` compares **actual string contents**.

### Learning

Whenever comparing strings in Java, use `.equals()` unless I intentionally want to compare references.

---

# 2. Forgetting about `exit 0`

I initially implemented

```java
exit
```

while CodeCrafters expected

```bash
exit 0
```

### Learning

Always read the challenge statement carefully.

A single extra argument can fail all test cases.

---

# 3. Repeating `substring(5)` multiple times

### Before

```java
command.substring(5)
command.substring(5)
command.substring(5)
```

### Better

```java
String cmd = command.substring(5);
```

### Learning

Store repeated calculations inside variables.

This improves:

* readability
* performance
* maintainability

---

# 4. Builtin Typo

I accidentally wrote

```java
cmd.equals("exit") ||
cmd.equals("exit")
```

instead of

```java
cmd.equals("exit") ||
cmd.equals("echo")
```

### Learning

Tiny typos can completely change program behaviour.

Always read conditions carefully.

---

# 5. Wrong split()

### Wrong

```java
command.split("")
```

Output:

```
ls -l

↓

["l","s"," ","-","l"]
```

### Correct

```java
command.split(" ")
```

Output

```
ls -l

↓

["ls","-l"]
```

### Learning

`split("")`

splits characters.

`split(" ")`

splits words.

---

# 6. Repeating PATH search twice

I copied the same PATH searching code for

* type
* external commands

### Learning

Whenever the same logic appears twice,

move it into a helper function.

Example

```java
File getExecutable(String cmd)
```

---

# Realisations

## Shell = Decision Maker

The shell does not execute everything itself.

It decides

```
Input
   │
   ▼
Builtin?
   │
 ├── Yes → Execute inside Java
 │
 └── No
      │
      ▼
Search PATH
      │
 ├── Found → Execute Program
 │
 └── Not Found
```

The shell is mostly a dispatcher.

---

# PATH

Initially I thought PATH contained commands.

Actually PATH contains **directories**.

Example

```
PATH

/usr/bin
/usr/local/bin
/home/mani/bin
```

Each directory may contain

```
grep
ls
cat
java
```

The shell searches one directory at a time.

---

# File class

I learned

```java
File file =
new File(directory, cmd);
```

does **not**

open a file.

It simply represents

```
directory + command
```

Example

```
directory

/usr/bin

cmd

grep

↓

File

/usr/bin/grep
```

---

# File methods

```java
exists()
```

Checks if the file exists.

---

```java
isFile()
```

Checks it is a normal file.

Not

* folder
* directory

---

```java
canExecute()
```

Checks execute permission.

Without execute permission,

Linux cannot run the file.

---

# Runtime

This was one of the biggest realisations.

Every Java program has one Runtime.

```
Java Program

↓

Runtime

↓

Operating System
```

Runtime is Java's bridge to the operating system.

---

# Runtime.getRuntime()

Returns the Runtime object.

Think

> "Give me access to the operating system."

---

# exec()

```
Runtime.getRuntime().exec(parts)
```

means

> Execute this program.

Example

```
parts

[
"/usr/bin/grep",
"hello",
"file.txt"
]
```

Java asks Linux

```
Run

/usr/bin/grep hello file.txt
```

---

# Process Object

This was the hardest concept.

```
Process process =
Runtime.getRuntime().exec(...)
```

does two things

1. Starts another program.

2. Gives Java a handle to that running program.

Think

```
Running Program

▲

Process object

▲

My Java Program
```

The Process object lets me

* wait
* read output
* destroy process
* check exit code

---

# getInputStream()

Initially confusing.

It is **NOT**

keyboard input.

It is

the output produced by the child program.

Example

```
grep

↓

prints

↓

InputStream

↓

My Java Program
```

---

# transferTo(System.out)

Means

```
Take everything
the child process printed

↓

print it on my console.
```

---

# waitFor()

Without it

```
$

appears immediately.
```

With it

the shell waits until the command finishes.

Exactly like Bash.

---

# Why replace

```java
parts[0]
```

Initially

```
[
"grep",
"hello"
]
```

After PATH search

```
[
"/usr/bin/grep",
"hello"
]
```

This guarantees Java executes the exact executable found during the search.

---

# Important Java APIs Learned

## Scanner

```java
Scanner scanner =
new Scanner(System.in);
```

Reads user input.

---

## System.getenv()

```java
System.getenv("PATH")
```

Reads environment variables.

---

## File.pathSeparator

Returns

Linux

```
:
```

Windows

```
;
```

Makes the code platform-independent.

---

## Process

Represents a running program.

---

## Runtime

Allows Java to communicate with the operating system.

---

# Shell Execution Flow

```
Read Input

↓

exit?

↓

echo?

↓

type?

↓

Search PATH

↓

Executable Found?

↓

Run Program

↓

Read Output

↓

Wait

↓

Prompt Again
```

---

# Things I Should Improve

* Create helper methods instead of repeating code.
* Use meaningful variable names.
* Read challenge instructions more carefully.
* Avoid copy-pasting logic.
* Separate builtin logic from external command logic.
* Handle stderr as well as stdout.
* Learn `ProcessBuilder` after understanding `Runtime.exec()`.

---

# Stage 1 Checklist

* [x] Infinite shell loop
* [x] Prompt (`$`)
* [x] Exit command
* [x] Echo builtin
* [x] Type builtin
* [x] PATH searching
* [x] File existence checking
* [x] Executable permission checking
* [x] Running external commands
* [x] Reading process output
* [x] Waiting for process completion

---

# Biggest Takeaways

1. A shell is mainly a **command dispatcher**, not the command itself.
2. PATH stores **directories**, not executable names.
3. `File` objects represent paths—they don't open files.
4. `Runtime.exec()` asks the operating system to launch a new process.
5. `Process` is a handle to that running program.
6. `getInputStream()` reads the child process's output.
7. `waitFor()` makes the shell behave like a real terminal.
8. Small mistakes (`==`, `split("")`, typos) can completely break shell behavior.
9. Avoid duplicating logic—extract reusable methods early.

---

```java
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        Scanner mani = new Scanner(System.in);
        
       
        while(true){
            System.out.print("$ ");
            String command = mani.nextLine();
            if(command.equals("exit")){
                mani.close();
               
                break;

            }
            if(command.startsWith("echo ")){
                System.out.println(command.substring(5));
            }
           else if(command.startsWith("type ")){
              String cmd=command.substring(5);
              if(cmd.equals("exit")||cmd.equals("echo")||cmd.equals("type")){
                System.out.println(cmd+" "+"is a shell builtin");
              }else{
                String pathenv=System.getenv("PATH");
                String [] directories= pathenv.split(java.io.File.pathSeparator);
                boolean found=false;
                for (String directory : directories){
                    java.io.File file= new java.io.File(directory,cmd);
                    if(file.exists()&&file.isFile()&& file.canExecute()){
                        System.out.println(cmd+" is "+file.getAbsolutePath());
                        found=true;
                        break;
                    }

                }
                if(!found){
                    System.out.println(cmd + ": not found");
                }


              }

               
                


            }
            else{
                String parts []=command.split(" ");
                String cmd=parts[0];
                String pathenv=System.getenv("PATH");
                String directories []=pathenv.split(java.io.File.pathSeparator);
                boolean found=false;
                for(String directory : directories){
                    java.io.File file= new java.io.File(directory,cmd);
                    if(file.exists()&& file.isFile()&& file.canExecute()){
                        
                        Process process= Runtime.getRuntime().exec(parts);
                        process.getInputStream().transferTo(System.out);
                        process.getErrorStream().transferTo(System.err);
                        process.waitFor();
                        found=true;
                        break;
                    }

                }
                if(!found){
                    System.out.println(command + ": command not found");
                }
            
            }

        }
        
        
        
    }
}

```