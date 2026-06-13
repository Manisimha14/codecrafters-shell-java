import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        
        System.out.print("$ ");
        Scanner mani= new Scanner(System.in);
        String command=mani.nextLine();
        System.out.print(command+":"+" "+"command not found");
        mani.close();
    }
}
