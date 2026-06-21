# CodeCrafters Shell - Redirection Complete Revision Notes

---

# What is Redirection?

Redirection changes where a command writes its output.

Normally

```
stdout (1) ----> Terminal
stderr (2) ----> Terminal
```

After redirection

```
stdout ----> File

or

stderr ----> File
```

---

# File Descriptors

| FD | Name | Default |
|----|------|----------|
| 0 | stdin | Keyboard |
| 1 | stdout | Terminal |
| 2 | stderr | Terminal |

---

# Supported Operators

| Operator | Meaning |
|----------|---------|
| > | stdout overwrite |
| 1> | stdout overwrite |
| >> | stdout append |
| 1>> | stdout append |
| 2> | stderr overwrite |
| 2>> | stderr append |

---

# Variables Needed

```java
String outputFile = null;
String errorFile = null;

boolean appendOutput = false;
boolean appendError = false;
```

---

# Parsing Redirection

```java
for (int i = 0; i < parts.size(); i++) {

    String token = parts.get(i);

    if (token.equals(">") || token.equals("1>")) {

        outputFile = parts.get(i + 1);
        appendOutput = false;

        parts = new ArrayList<>(parts.subList(0, i));
        break;
    }

    if (token.equals(">>") || token.equals("1>>")) {

        outputFile = parts.get(i + 1);
        appendOutput = true;

        parts = new ArrayList<>(parts.subList(0, i));
        break;
    }

    if (token.equals("2>")) {

        errorFile = parts.get(i + 1);
        appendError = false;

        parts = new ArrayList<>(parts.subList(0, i));
        break;
    }

    if (token.equals("2>>")) {

        errorFile = parts.get(i + 1);
        appendError = true;

        parts = new ArrayList<>(parts.subList(0, i));
        break;
    }
}
```

---

# Why do we remove tokens?

Input

```
echo hello > out.txt
```

Initially

```java
parts

[
 echo,
 hello,
 >,
 out.txt
]
```

After

```java
parts = new ArrayList<>(parts.subList(0,index));
```

becomes

```java
[
 echo,
 hello
]
```

Now the command executes normally.

---

# Builtin Commands

Builtins don't use ProcessBuilder.

Instead we write directly using FileOutputStream.

---

## echo

```java
String text = String.join(" ", parts.subList(1, parts.size()));

if (errorFile != null) {
    new FileOutputStream(errorFile, appendError).close();
}

if (outputFile != null) {

    try(FileOutputStream fos =
            new FileOutputStream(outputFile, appendOutput)) {

        fos.write((text + System.lineSeparator()).getBytes());
    }

}
else{
    System.out.println(text);
}
```

---

## pwd

```java
if (errorFile != null) {
    new FileOutputStream(errorFile, appendError).close();
}

if (outputFile != null) {

    try(FileOutputStream fos =
            new FileOutputStream(outputFile, appendOutput)) {

        fos.write(
            (currentDirectory + System.lineSeparator()).getBytes()
        );
    }

}
else{
    System.out.println(currentDirectory);
}
```

---

# External Commands

Create ProcessBuilder

```java
ProcessBuilder pb = new ProcessBuilder(parts);
```

---

## Redirect stdout

Overwrite

```java
pb.redirectOutput(
    ProcessBuilder.Redirect.to(
        new File(outputFile)
    )
);
```

Append

```java
pb.redirectOutput(
    ProcessBuilder.Redirect.appendTo(
        new File(outputFile)
    )
);
```

---

## Redirect stderr

Overwrite

```java
pb.redirectError(
    ProcessBuilder.Redirect.to(
        new File(errorFile)
    )
);
```

Append

```java
pb.redirectError(
    ProcessBuilder.Redirect.appendTo(
        new File(errorFile)
    )
);
```

---

# Starting the Process

```java
Process process = pb.start();
```

---

# stdout Thread

Only if stdout isn't redirected.

```java
Thread stdoutThread = null;

if(outputFile == null){

    stdoutThread = new Thread(() ->{

        try{

            process.getInputStream()
                   .transferTo(System.out);

        }catch(IOException e){}

    });

    stdoutThread.start();
}
```

---

# stderr Thread

Only if stderr isn't redirected.

```java
Thread stderrThread = null;

if(errorFile == null){

    stderrThread = new Thread(() ->{

        try{

            process.getErrorStream()
                   .transferTo(System.err);

        }catch(IOException e){}

    });

    stderrThread.start();
}
```

---

# Wait for Threads

```java
if(stdoutThread != null){
    stdoutThread.join();
}

if(stderrThread != null){
    stderrThread.join();
}

process.waitFor();
```

---

# Complete Flow

```
User types command
        │
        ▼
parseCommand()
        │
        ▼
Detect > >> 2> 2>>
        │
        ▼
Remove redirection tokens
        │
        ▼
Builtin ?
   │          │
 Yes         No
 │            │
 ▼            ▼
Write     ProcessBuilder
using          │
FileOutputStream
              ▼
redirectOutput()
redirectError()
              ▼
start()
              ▼
stdout thread?
stderr thread?
              ▼
waitFor()
```

---

# Examples

## >

```
echo Hello > file.txt
```

Result

```
file.txt

Hello
```

---

## >>

```
echo Hello >> file.txt
```

Result

```
Existing Content
Hello
```

---

## 2>

```
cat abc xyz 2> err.txt
```

Terminal

```
abc
```

err.txt

```
cat: xyz: No such file or directory
```

---

## 2>>

```
cat abc xyz 2>> err.txt
```

Adds the error message to the end of err.txt.

---

# ProcessBuilder APIs

Overwrite stdout

```java
ProcessBuilder.Redirect.to(file)
```

Append stdout

```java
ProcessBuilder.Redirect.appendTo(file)
```

Overwrite stderr

```java
ProcessBuilder.Redirect.to(file)
```

Append stderr

```java
ProcessBuilder.Redirect.appendTo(file)
```

---

# FileOutputStream APIs

Overwrite

```java
new FileOutputStream(file)
```

or

```java
new FileOutputStream(file,false)
```

Append

```java
new FileOutputStream(file,true)
```

---

# Common Bugs

## String Comparison

❌ Wrong

```java
token == ">"
```

✅ Correct

```java
token.equals(">")
```

---

## Off-by-One

❌

```java
index + 1 <= parts.size()
```

✅

```java
index + 1 < parts.size()
```

---

## Starting Thread Twice

❌

```java
stdoutThread.start();
stdoutThread.start();
```

---

## Forgetting join()

```java
stdoutThread.join();
stderrThread.join();

process.waitFor();
```

---

## Echo Formatting

❌

```java
String.join("", ...)
```

Output

```
HelloWorld
```

✅

```java
String.join(" ", ...)
```

Output

```
Hello World
```

---

# Operator Summary

| Operator | Stream | Overwrite | Append |
|----------|--------|-----------|---------|
| > | stdout | ✅ | ❌ |
| 1> | stdout | ✅ | ❌ |
| >> | stdout | ❌ | ✅ |
| 1>> | stdout | ❌ | ✅ |
| 2> | stderr | ✅ | ❌ |
| 2>> | stderr | ❌ | ✅ |

---

# Revision Checklist

✅ Parse redirection operators

✅ Remove operator and filename from arguments

✅ Track outputFile/errorFile

✅ Track appendOutput/appendError

✅ Builtins use FileOutputStream

✅ External commands use ProcessBuilder

✅ Don't create stdout thread if stdout is redirected

✅ Don't create stderr thread if stderr is redirected

✅ Create empty error file for builtins

✅ Wait for threads

✅ process.waitFor()

---

**Stages Covered**

- ✅ Redirect stdout (`>`, `1>`)
- ✅ Redirect stderr (`2>`)
- ✅ Append stdout (`>>`, `1>>`)
- ✅ Append stderr (`2>>`)

**Next Stage:** Background Jobs (`&`) and `jobs` builtin.