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
            }else{
            System.out.println(command + ":" + " " + "command not found");
            }

        }
        
        
        
    }
}
