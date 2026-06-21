# 📘 CodeCrafters Shell - Background Jobs (Complete Revision Notes)

---

# Table of Contents

1. Background Jobs (`&`)
2. Registering `jobs` Builtin
3. Running Commands in Background
4. Printing Background Output
5. Tracking Jobs
6. Marker Logic (`+`, `-`, ` `)
7. Reaping Jobs
8. Automatic Reaping
9. Job Number Recycling
10. Job Data Structure
11. Complete Algorithms
12. Common Pitfalls
13. Useful Code Snippets
14. Stage-wise Summary

---

# 1. Background Jobs (`&`)

Normally the shell waits for a command to finish.

```
$ sleep 5
(wait 5 seconds)
$
```

Appending `&` makes the shell run it in the background.

```
$ sleep 5 &
[1] 12345
$
```

The shell immediately returns the prompt.

---

## Detecting Background Execution

```java
boolean background = false;

if (!parts.isEmpty() &&
    parts.get(parts.size() - 1).equals("&")) {

    background = true;
    parts.remove(parts.size() - 1);
}
```

---

# 2. Registering jobs Builtin

Initially:

```
type jobs
```

should print

```
jobs is a shell builtin
```

Simply include

```java
target.equals("jobs")
```

inside

```java
type
```

builtin.

---

# 3. Running Commands in Background

Foreground

```
shell
   │
   ▼
start process
   │
waitFor()
   │
prompt
```

Background

```
shell
   │
start process
   │
NO wait
   │
prompt immediately
```

---

## Code

```java
ProcessBuilder pb = new ProcessBuilder(parts);

pb.inheritIO();

Process process = pb.start();

Job job = new Job(jobId, process, originalCommand);

jobs.add(job);

System.out.println("[" + jobId + "] " + process.pid());
```

Notice

```
NO

process.waitFor();
```

---

# 4. Background Output

Background jobs should still print to terminal.

Use

```java
pb.inheritIO();
```

instead of manually copying streams.

Without it

```
background output
```

is lost.

With it

```
Done sleeping
```

appears automatically.

---

# 5. Job Class

Every background process is stored.

```java
static class Job {

    int jobId;

    Process process;

    String command;

    String status;

    Job(int jobId,
        Process process,
        String command){

        this.jobId = jobId;
        this.process = process;
        this.command = command;
        this.status = "Running";
    }
}
```

---

Global table

```java
private static List<Job> jobs = new ArrayList<>();
```

---

# 6. Jobs Builtin

Displays

```
Running
Done
```

jobs.

General algorithm

```
Copy job list

↓

Update status

↓

Calculate markers

↓

Print jobs

↓

Remove Done jobs
```

---

## Updating Status

```java
for(Job job : currentJobs){

    if(!job.process.isAlive()){

        job.process.waitFor();

        job.status="Done";

        finishedJobs.add(job);

    }else{

        job.status="Running";
    }

}
```

---

# 7. Marker Logic

There are three markers.

```
+
-
space
```

Meaning

```
+ → newest job

- → second newest

space → all others
```

---

## Example

Three jobs

```
Job1

Job2

Job3
```

Output

```
[1]

[2]-

[3]+
```

---

Two jobs

```
Job1

Job2
```

Output

```
[1]-

[2]+
```

---

One job

```
Job1
```

Output

```
[1]+
```

---

## Code

```java
char marker=' ';

if(i==currentJobs.size()-1)
    marker='+';

else if(i==currentJobs.size()-2)
    marker='-';
```

---

# 8. Done Jobs

Running jobs

```
sleep 10 &
```

Done jobs

```
sleep 10
```

Notice

```
&
```

must be removed.

---

Code

```java
String displayCommand = job.command;

if(job.status.equals("Done")){

    displayCommand =
        displayCommand.replaceFirst(
            "\\s*&\\s*$",
            ""
        );
}
```

---

# 9. Reaping Jobs

Zombie process

```
Program finished

↓

OS waiting

↓

Shell must collect exit status
```

---

## Algorithm

```
Loop

↓

Finished ?

↓

Yes

↓

Done

↓

Remove from job table
```

---

## Code

```java
if(!job.process.isAlive()){

    job.process.waitFor();

    job.status="Done";

    finishedJobs.add(job);

}
```

---

# 10. Automatic Reaping

Before every prompt

```
Completed jobs

↓

Print Done

↓

Remove

↓

Print prompt
```

Flow

```
execute command

↓

command output

↓

reapJobs()

↓

$

```

---

## reapJobs()

```java
private static void reapJobs()
        throws InterruptedException{

    List<Job> currentJobs =
        new ArrayList<>(jobs);

    List<Job> finishedJobs =
        new ArrayList<>();

    for(Job job:currentJobs){

        if(!job.process.isAlive()){

            job.process.waitFor();

            job.status="Done";

            finishedJobs.add(job);

        }else{

            job.status="Running";
        }

    }

    for(int i=0;i<currentJobs.size();i++){

        Job job=currentJobs.get(i);

        char marker=' ';

        if(i==currentJobs.size()-1)
            marker='+';

        else if(i==currentJobs.size()-2)
            marker='-';

        if(job.status.equals("Done")){

            System.out.printf(
                "[%d]%c  %-24s%s%n",
                job.jobId,
                marker,
                "Done",
                job.command.replaceFirst(
                    "\\s*&\\s*$",
                    ""
                )
            );

        }

    }

    jobs.removeAll(finishedJobs);
}
```

---

# 11. Recycling Job Numbers

Do NOT use

```java
nextJobId++;
```

Instead

```
Current Jobs

↓

Find highest job id

↓

Highest + 1
```

---

Example

```
Job1

Job2
```

Job2 finishes

Remaining

```
Job1
```

Next job

```
Job2
```

---

If table empty

```
[]
```

Next job

```
1
```

---

## Code

```java
private static int getNextJobId(){

    if(jobs.isEmpty())
        return 1;

    int max=0;

    for(Job job:jobs){

        max=Math.max(max,job.jobId);

    }

    return max+1;

}
```

---

# 12. Creating Background Job

```java
int jobId=getNextJobId();

Job job=new Job(
        jobId,
        process,
        originalCommand
);

jobs.add(job);

System.out.println(
        "["+jobId+"] "+process.pid()
);
```

---

# 13. Complete Lifecycle

```
User types

sleep 10 &

↓

Shell creates process

↓

Store Job

↓

Print

[1] PID

↓

Prompt

↓

Process exits

↓

reapJobs()

↓

Print Done

↓

Remove job

↓

Table empty
```

---

# 14. Common Pitfalls

## Forgetting to remove '&'

Wrong

```
Done sleep 10 &
```

Correct

```
Done sleep 10
```

---

## Calling waitFor()

Wrong

```java
process.waitFor();
```

Background process blocks shell.

---

Correct

Never call it while starting background job.

---

## Forgetting inheritIO()

Wrong

```
Background output missing
```

Correct

```java
pb.inheritIO();
```

---

## Using nextJobId

Wrong

```
1

2

3

4

5

...
```

Correct

```
1

2

↓

2 removed

↓

Reuse 2
```

---

## Removing jobs before printing

Wrong

```
Remove

↓

Print
```

Done job disappears.

Correct

```
Print

↓

Remove
```

---

## Marker Calculation

Always calculate markers on

```
currentJobs
```

Never

```
runningJobs
```

---

# 15. Time Complexity

Adding Job

```
O(1)
```

Listing Jobs

```
O(n)
```

Reaping

```
O(n)
```

Finding Next Job Number

```
O(n)
```

---

# 16. Stage Timeline

### Stage 1

✅ Register jobs builtin

---

### Stage 2

✅ Run background commands

```
&
```

---

### Stage 3

✅ Background stdout/stderr

```
inheritIO()
```

---

### Stage 4

✅ Store Job objects

---

### Stage 5

✅ jobs lists one running job

---

### Stage 6

✅ Multiple jobs

```
+

-

space
```

---

### Stage 7

✅ Reap finished jobs

```
Done
```

---

### Stage 8

✅ Automatic reaping

---

### Stage 9

✅ Recycling Job Numbers

---

# Final Architecture

```
             User
               │
               ▼
        Parse Command
               │
     ┌─────────┴─────────┐
     │                   │
 Builtin             External
     │                   │
     │              Background ?
     │                   │
     │         ┌─────────┴────────┐
     │         │                  │
     │       Yes                 No
     │         │                  │
     │     Create Job        waitFor()
     │         │                  │
     └─────────┴──────────┬───────┘
                          │
                    reapJobs()
                          │
                    Remove Done
                          │
                      Print Prompt
```

---

# Revision Checklist ✅

- [ ] Detect `&`
- [ ] Remove `&` from arguments
- [ ] `pb.inheritIO()`
- [ ] Create `Job`
- [ ] Store in `jobs`
- [ ] Print `[jobId] pid`
- [ ] Implement `jobs`
- [ ] Marker logic (`+`, `-`, ` `)
- [ ] Detect finished jobs
- [ ] Print `Done`
- [ ] Remove finished jobs
- [ ] Automatic reaping
- [ ] Recycle job numbers
- [ ] Remove `&` only for `Done` jobs