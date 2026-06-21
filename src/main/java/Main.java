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

                // Not an escapable character.
                current.append('\\');
                continue;
            }
            if (ch == '\\' && !insideQuote && !insideDoubleQuote) {
                escaping = true;
                continue;
            }

            // Toggle quote mode
            if (ch == '\'' && !insideDoubleQuote) {
                insideQuote = !insideQuote;
                continue;
            }
            if (ch == '"' && !insideQuote) {
                insideDoubleQuote = !insideDoubleQuote;
                continue;
            }

            // Space outside quotes separates arguments
            else if (Character.isWhitespace(ch) && !insideQuote && !insideDoubleQuote) {

                // Ignore multiple consecutive spaces
                if (current.length() > 0) {
                    result.add(current.toString());
                    current.setLength(0);
                }

            }

            // Normal character
            else {
                current.append(ch);
            }
        }

        // Add the final argument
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
            String command = mani.nextLine();
            if (command.equals("exit")) {
                mani.close();

                break;

            }
            if (command.startsWith("echo ")) {
                List<String> parts = parseCommand(command);

                // parts.get(0) is "echo" itself, so print everything after it
                System.out.println(String.join(" ", parts.subList(1, parts.size())));

            } else if (command.equals("pwd")) {
                System.out.println(currentdirectory);
            } else if (command.startsWith("cd")) {
                String path = command.substring(3);

                java.io.File file;
                if (path.equals("~")) {
                    path = System.getenv("HOME");
                }

                if (path.startsWith("/")) {
                    // Absolute path
                    file = new java.io.File(path);
                } else {
                    // Relative path
                    file = new java.io.File(currentdirectory, path);
                }

                if (file.exists() && file.isDirectory()) {
                    currentdirectory = file.getCanonicalPath();
                } else {
                    System.out.println("cd: " + path + ": No such file or directory");
                }
            } else if (command.startsWith("type ")) {
                String cmd = command.substring(5);
                if (cmd.equals("exit") || cmd.equals("echo") || cmd.equals("type") ||
                        cmd.equals("pwd") || cmd.equals("cd")) {
                    System.out.println(cmd + " " + "is a shell builtin");
                } else {
                    String pathenv = System.getenv("PATH");
                    String[] directories = pathenv.split(java.io.File.pathSeparator);
                    boolean found = false;
                    for (String directory : directories) {
                        java.io.File file = new java.io.File(directory, cmd);
                        if (file.exists() && file.isFile() && file.canExecute()) {
                            System.out.println(cmd + " is " + file.getAbsolutePath());
                            found = true;
                            break;
                        }

                    }
                    if (!found) {
                        System.out.println(cmd + ": not found");
                    }

                }

            } else {
                List<String> partsList = parseCommand(command);
                String cmd = partsList.get(0);
                String pathenv = System.getenv("PATH");
                String directories[] = pathenv.split(java.io.File.pathSeparator);
                boolean found = false;
                for (String directory : directories) {
                    java.io.File file = new java.io.File(directory, cmd);
                    if (file.exists() && file.isFile() && file.canExecute()) {

                        Process process = Runtime.getRuntime().exec(partsList.toArray(new String[0]));
                        process.getInputStream().transferTo(System.out);
                        process.getErrorStream().transferTo(System.err);
                        process.waitFor();
                        found = true;
                        break;
                    }

                }
                if (!found) {
                    System.out.println(command + ": command not found");
                }

            }

        }

    }
}