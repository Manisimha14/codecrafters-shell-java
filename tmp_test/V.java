import java.io.*;
public class V { public static void main(String[] a) throws Exception { try (var in = new DataInputStream(new FileInputStream("target/classes/Main.class"))) { in.readInt(); in.readUnsignedShort(); System.out.println(in.readUnsignedShort()); } } }
