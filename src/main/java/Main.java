import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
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

            String cmd = parts.get(0);

            if (cmd.equals("echo")) {

                System.out.println(String.join(" ", parts.subList(1, parts.size())));

            } else if (cmd.equals("pwd")) {
                System.out.println(currentdirectory);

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
                            target.equals("pwd") || target.equals("cd")) {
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

            } else {

                String pathenv = System.getenv("PATH");
                String[] directories = pathenv.split(java.io.File.pathSeparator);
                boolean found = false;
                for (String directory : directories) {
                    java.io.File file = new java.io.File(directory, cmd);
                    if (file.exists() && file.isFile() && file.canExecute()) {

                        Process process = Runtime.getRuntime().exec(parts.toArray(new String[0]));

                        Thread stdoutThread = new Thread(() -> {
                            try {
                                process.getInputStream().transferTo(System.out);
                            } catch (java.io.IOException e) {

                            }
                        });
                        Thread stderrThread = new Thread(() -> {
                            try {
                                process.getErrorStream().transferTo(System.err);
                            } catch (java.io.IOException e) {

                            }
                        });
                        stdoutThread.start();
                        stderrThread.start();
                        stdoutThread.join();
                        stderrThread.join();
                        process.waitFor();

                        found = true;
                        break;
                    }
                }
                if (!found) {
                    System.out.println(cmd + ": command not found");
                }
            }
        }
    }
}