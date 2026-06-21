import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.TimeUnit;


public class Main {
    private static void reapJobs() throws InterruptedException {

        List<Job> currentJobs = new ArrayList<>(jobs);
        List<Job> finishedJobs = new ArrayList<>();

        // Update status of every job
        for (Job job : currentJobs) {

            if (job.process.waitFor(0, TimeUnit.SECONDS)) {
                job.status = "Done";
                finishedJobs.add(job);
            } else {
                job.status = "Running";
            }
        }

        // Print all jobs in job-number order
        for (int i = 0; i < currentJobs.size(); i++) {

            Job job = currentJobs.get(i);

            char marker = ' ';

            if (i == currentJobs.size() - 1)
                marker = '+';
            else if (i == currentJobs.size() - 2)
                marker = '-';

            if (job.status.equals("Done")) {

                System.out.printf(
                        "[%d]%c  %-24s%s%n",
                        job.jobId,
                        marker,
                        "Done",
                        job.command.replaceFirst("\\s*&\\s*$", ""));
            }
        }

        jobs.removeAll(finishedJobs);
    }

    static class Job {

        int jobId;
        Process process;
        String command;
        String status;

        Job(int jobId, Process process, String command) {
            this.jobId = jobId;
            this.process = process;
            this.command = command;
            this.status = "Running";
        }
    }

    private static List<Job> jobs = new ArrayList<>();

    public static List<String> parseCommand(String command) {

        List<String> result = new ArrayList<>();

        StringBuilder current = new StringBuilder();

        boolean insideQuote = false;
        boolean insideDoubleQuote = false;
        boolean escaping = false;

        for (int i = 0; i < command.length(); i++) {

            char ch = command.charAt(i);
            if (escaping) {
                current.append(ch);
                escaping = false;
                continue;
            }
            if (insideDoubleQuote && ch == '\\') {

                if (i + 1 < command.length()) {

                    char next = command.charAt(i + 1);

                    if (next == '"' || next == '\\') {

                        escaping = true;
                        continue;
                    }
                }

                current.append('\\');
                continue;
            }
            if (ch == '\\' && !insideQuote && !insideDoubleQuote) {
                escaping = true;
                continue;
            }

            if (ch == '\'' && !insideDoubleQuote) {
                insideQuote = !insideQuote;
                continue;
            }
            if (ch == '"' && !insideQuote) {
                insideDoubleQuote = !insideDoubleQuote;
                continue;
            }

            else if (Character.isWhitespace(ch) && !insideQuote && !insideDoubleQuote) {

                if (current.length() > 0) {
                    result.add(current.toString());
                    current.setLength(0);
                }

            }

            else {
                current.append(ch);
            }
        }

        if (current.length() > 0) {
            result.add(current.toString());
        }

        return result;
    }

    private static int getNextJobId() {

        if (jobs.isEmpty()) {
            return 1;
        }
    
        int max = 0;
    
        for (Job job : jobs) {
            if (job.jobId > max) {
                max = job.jobId;
            }
        }
    
        return max + 1;
    }

    public static void main(String[] args) throws Exception {
        Scanner mani = new Scanner(System.in);
        String currentdirectory = System.getProperty("user.dir");

        while (true) {
            
            System.out.print("$ ");
            if (!mani.hasNextLine()) {

                break;
            }
            String command = mani.nextLine();
            
           

            if (command.equals("exit") || command.equals("exit 0")) {
                mani.close();
                break;
            }

            List<String> parts = parseCommand(command);

            if (parts.isEmpty()) {
                continue;
            }
            String originalCommand = command;
            boolean background = false;

            if (!parts.isEmpty() && parts.get(parts.size() - 1).equals("&")) {
                background = true;
                parts.remove(parts.size() - 1);
            }

            String outputfile = null;
            String errorfile = null;
            boolean appendoutput = false;
            boolean appenderror = false;
            for (int index = 0; index < parts.size(); index++) {
                String token = parts.get(index);
                if (token.equals(">") || token.equals("1>")) {
                    if (index + 1 < parts.size()) {
                        outputfile = parts.get(index + 1);
                        appendoutput = false;
                        parts = new ArrayList<>(parts.subList(0, index));
                    }
                    break;
                }
                if (token.equals("2>")) {

                    if (index + 1 < parts.size()) {
                        errorfile = parts.get(index + 1);
                        appenderror = false;
                        parts = new ArrayList<>(parts.subList(0, index));
                    }
                    break;
                }
                if (token.equals(">>") || token.equals("1>>")) {
                    if (index + 1 < parts.size()) {
                        outputfile = parts.get(index + 1);
                        appendoutput = true;
                        parts = new ArrayList<>(parts.subList(0, index));
                    }
                    break;
                }
                if (token.equals("2>>")) {

                    if (index + 1 < parts.size()) {
                        errorfile = parts.get(index + 1);
                        appenderror = true;
                        parts = new ArrayList<>(parts.subList(0, index));
                    }
                    break;
                }
            }

            String cmd = parts.get(0);

            if (cmd.equals("echo")) {
                String text = String.join(" ", parts.subList(1, parts.size()));
                if (errorfile != null) {
                    new java.io.FileOutputStream(errorfile, appenderror).close();
                }
                if (outputfile != null) {
                    try (java.io.FileOutputStream fos = new java.io.FileOutputStream(outputfile, appendoutput)) {
                        fos.write((text + System.lineSeparator()).getBytes());

                    } catch (Exception e) {
                        System.out.println(e);

                    }
                } else {
                    System.out.println(text);
                }

            } else if (cmd.equals("pwd")) {
                if (errorfile != null) {
                    new java.io.FileOutputStream(errorfile, appenderror).close();
                }
                if (outputfile != null) {
                    try (java.io.FileOutputStream fos = new java.io.FileOutputStream(outputfile, appendoutput)) {
                        fos.write((currentdirectory + System.lineSeparator()).getBytes());

                    } catch (Exception e) {
                        System.out.println(e);

                    }
                } else {
                    System.out.println(currentdirectory);
                }

            } else if (cmd.equals("cd")) {

                String path;
                if (parts.size() < 2) {
                    path = System.getenv("HOME");
                } else {
                    path = parts.get(1);
                }

                java.io.File file;
                if (path.equals("~")) {
                    path = System.getenv("HOME");
                }

                if (path.startsWith("/")) {

                    file = new java.io.File(path);
                } else {

                    file = new java.io.File(currentdirectory, path);
                }

                if (file.exists() && file.isDirectory()) {
                    currentdirectory = file.getCanonicalPath();
                } else {
                    System.out.println("cd: " + path + ": No such file or directory");
                }

            } else if (cmd.equals("type")) {

                if (parts.size() < 2) {
                    System.out.println("type: missing argument");
                } else {
                    String target = parts.get(1);
                    if (target.equals("exit") || target.equals("echo") || target.equals("type") ||
                            target.equals("pwd") || target.equals("cd") || target.equals("jobs")) {
                        System.out.println(target + " is a shell builtin");
                    } else {
                        String pathenv = System.getenv("PATH");
                        String[] directories = pathenv.split(java.io.File.pathSeparator);
                        boolean found = false;
                        for (String directory : directories) {
                            java.io.File file = new java.io.File(directory, target);
                            if (file.exists() && file.isFile() && file.canExecute()) {
                                System.out.println(target + " is " + file.getAbsolutePath());
                                found = true;
                                break;
                            }
                        }
                        if (!found) {
                            System.out.println(target + ": not found");
                        }
                    }
                }

            } else if (cmd.equals("jobs")) {

                List<Job> runningJobs = new ArrayList<>();
                List<Job> currentJobs = new ArrayList<>(jobs);
                List<Job> finishedJobs = new ArrayList<>();
                for (Job job : currentJobs) {

                    if (!job.process.isAlive()) {

                        job.process.waitFor(); // reap it

                        job.status = "Done";
                        finishedJobs.add(job);

                    } else {

                        job.status = "Running";
                    }

                }

                for (Job job : jobs) {
                    if (job.process.isAlive()) {
                        runningJobs.add(job);
                    }
                }

                for (int i = 0; i < currentJobs.size(); i++) {

                    Job job = currentJobs.get(i);

                    char marker = ' ';

                    if (i == currentJobs.size() - 1)
                        marker = '+';
                    else if (i == currentJobs.size() - 2)
                        marker = '-';

                    String displayCommand = job.command;

                    if (job.status.equals("Done")) {
                        displayCommand = displayCommand.replaceFirst("\\s*&\\s*$", "");
                    }

                    System.out.printf(
                            "[%d]%c  %-24s%s%n",
                            job.jobId,
                            marker,
                            job.status,
                            displayCommand);
                }
                jobs.removeAll(finishedJobs);
            }

            else {

                String pathenv = System.getenv("PATH");
                String[] directories = pathenv.split(java.io.File.pathSeparator);
                boolean found = false;
                for (String directory : directories) {
                    java.io.File file = new java.io.File(directory, cmd);
                    if (file.exists() && file.isFile() && file.canExecute()) {

                        ProcessBuilder pb = new ProcessBuilder(parts);
                        if (background) {
                            pb.inheritIO();
                        }

                        if (outputfile != null) {
                            if (appendoutput) {
                                pb.redirectOutput(ProcessBuilder.Redirect.appendTo(new File(outputfile)));
                            } else {
                                pb.redirectOutput(ProcessBuilder.Redirect.to(new File(outputfile)));
                            }

                        }
                        if (errorfile != null) {
                            if (appenderror) {
                                pb.redirectError(ProcessBuilder.Redirect.appendTo(new File(errorfile)));
                            } else {
                                pb.redirectError(ProcessBuilder.Redirect.to(new File(errorfile)));
                            }
                        }

                        Process process = pb.start();
                        if (background) {
                            int jobId = getNextJobId();

                            Job job = new Job(jobId, process, originalCommand);
                            jobs.add(job);

                            System.out.println("[" + jobId + "] " + process.pid());

                        }
                        if (!background) {
                            Thread stdoutThread = null;

                            if (outputfile == null) {
                                stdoutThread = new Thread(() -> {
                                    try {
                                        process.getInputStream().transferTo(System.out);
                                    } catch (java.io.IOException e) {

                                    }
                                });
                                stdoutThread.start();
                            }
                            Thread stderrThread = null;

                            if (errorfile == null) {
                                stderrThread = new Thread(() -> {
                                    try {
                                        process.getErrorStream().transferTo(System.err);
                                    } catch (IOException e) {
                                    }
                                });
                                stderrThread.start();
                            }

                            if (stdoutThread != null) {
                                stdoutThread.join();
                            }

                            if (stderrThread != null) {
                                stderrThread.join();
                            }
                            process.waitFor();
                        }

                        found = true;
                        break;
                    }
                }
                if (!found) {
                    System.out.println(cmd + ": command not found");
                }
            }
            if (!cmd.equals("jobs")) {
                reapJobs();
            }
        }
    }
}