
/**
 * RAF_READ_BS.java
 *
 * This program demonstrates how to read BACKING_STORE.bin using the RandomAccessFile api
 * 
 * A random access file permits reads/writes to specific byte
 * positions in a file. The seek() method permits moving to
 * specific potions of the file to read or write. 
 * Note this also allows a file to have "holes" by seeking to
 * position N and then writing data. Bytes (0 ... N-1) are empty
 * (i.e. are a hole.)
 *
 * Usage:
 *  java RAF_READ_BACKING_STORE
 */

import java.io.*;
import java.util.Scanner; 



public class RAF_READ_BACKING_STORE
{
    public static void main(String[] args) throws java.io.IOException {

        // the file representing the simulated  disk
            File fileName;
            RandomAccessFile disk = null;
            byte val;

        try {
                    fileName = new File("BACKING_STORE.bin");
                    disk = new RandomAccessFile(fileName, "r");

        }
          catch (IOException e) {
               System.err.println ("Unable to start the disk");
               System.exit(1);
          }
        
    //Reading Virtual address 
        try(Scanner fileInput = new Scanner(new File("addresses.txt"))) {
            while (fileInput.hasNextInt()){

                int address = fileInput.nextInt();
                    int pageNum = (address >> 8) & 0xFF;
                    int offsetNum = address & 0xFF; 
                 
                    disk.seek(address); 
                    val = disk.readByte(); 
                    //System.out.println("Page number: " + pageNum);
                    //System.out.println("offset number: " + offsetNum);

                    System.out.println("Address: " + address);
                    System.out.println("Value: " + val); 

            }
                disk.close(); 
                fileInput.close();
        } catch (Exception e){
            System.out.println("Error has occurred"); 
        }
             
             


    }
}

