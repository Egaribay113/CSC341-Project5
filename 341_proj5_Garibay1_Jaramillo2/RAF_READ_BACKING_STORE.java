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
import java.util.Arrays;
import java.util.Scanner; 


public class RAF_READ_BACKING_STORE
{
    // Sizes from the project spec
    static final int PAGE_SIZE = 256;       // bytes per page (and per frame)
    static final int NUM_PAGES = 256;       // entries in the page table
    static final int NUM_FRAMES = 256;      // frames in physical memory, we can try 128 for extra credit but it will require additional memory allocation and handling
    static final int TLB_SIZE = 16;         // entries in the TLB (Extra Credit but I think its needed for the TLB hits stats)

    public static void main(String[] args) throws java.io.IOException {

        // the file representing the simulated  disk
        File fileName;
        RandomAccessFile disk = null;
        byte val;

        // Represents the physical memory: 256 phyiscal frames x 256 bytes per frame/page
        byte[] memory = new byte[NUM_FRAMES * PAGE_SIZE];

        // Page table: frame number for the page, or -1 for nonloaded pages
        int[] pageTable = new int[NUM_PAGES];
        Arrays.fill(pageTable, -1);

        // TLB: entry i maps tlbPages[i] -> tlbFrames[i]
        int[] tlbPages = new int[TLB_SIZE];
        int[] tlbFrames = new int[TLB_SIZE];
        Arrays.fill(tlbPages, -1);
        int nextTlbEntry = 0;               // next TLB slot to replace (FIFO)
        int nextFreeFrame = 0;
        int nextFrameToReplace = 0; 
        int[] fifoQueue = new int[NUM_FRAMES]; 
        int fifoFirst = 0; 
        int fifoRear = 0; 
        int fifoCount = 0; 

        // Statistics 
        int totalAddresses = 0;
        int pageFaults = 0;
        int tlbHits = 0;

        try {
            fileName = new File("BACKING_STORE.bin"); //indentation here is to make the code more readable
            disk = new RandomAccessFile(fileName, "r");
        }
        catch (IOException e) {
            System.err.println ("Unable to start the disk");
            System.exit(1);
        }
        
        //Reading Virtual address 
        try (Scanner fileInput = new Scanner(new File("addresses.txt"));
        //included a print writer to the projectOut.txt file to write the output to the file, helps with debugging and grading
             PrintWriter writer = new PrintWriter(new FileWriter("projectOut.txt"))) {

            while (fileInput.hasNextInt()){

                int address = fileInput.nextInt();
                int pageNum = (address >> 8) & 0xFF;
                int offsetNum = address & 0xFF; 
                totalAddresses++; //increment the total addresses count

                // TODO: check the TLB, then the page table, and handle page faults
                int frameNum = -1;
                int physicalAddress = 0;
                boolean tlbHit = false; 

                //implementing a for loop to check all TLB entries 
                for(int i = 0; i < TLB_SIZE; i++){
                    if (tlbPages[i] == pageNum){
                        frameNum = tlbFrames[i];
                        tlbHits++; 
                        tlbHit = true; 
                        break; 

                    }
                }
                    //Validates whether TLB found page 
                if(frameNum == -1){

                    if(pageTable[pageNum] != -1){  
                        frameNum = pageTable[pageNum]; 
                    }
                }
                //Checks for page faults
                if(frameNum == -1) {
                    pageFaults++; //increments how many page faults there are. 

                    

                
                    if(nextFreeFrame < NUM_FRAMES) {

                        //This assigns an available frame
                            frameNum = nextFreeFrame; 
                            nextFreeFrame++; 
                    } else {

                            //Removal and replacement of the oldest frame from Queue 
                            frameNum = fifoQueue[fifoFirst]; //
                                fifoFirst = (fifoFirst + 1) % NUM_FRAMES; 
                                fifoCount--; 

                        //This replaces the previous frame
                    //frameNum = nextFrameToReplace; 

                //removes old TLB entries from the TLB to ensure consistent TLB mapping. 
                    for(int i = 0; i < TLB_SIZE; i++){
                        if(tlbFrames[i] == frameNum){
                            tlbPages[i] = -1; 
                            tlbFrames[i] = -1; 

                        }
                    }

                        //Removal of previous page table mappings 
                        for(int j = 0; j < NUM_PAGES; j++){
                            if(pageTable[j] == frameNum){
                                pageTable[j] = -1; 
                                break; 
                            }
                        }
                            //FIFO positioning replacement  
                            //nextFrameToReplace = (nextFrameToReplace + 1) % NUM_FRAMES; 

                    }
                        fifoQueue[fifoRear] = frameNum;
                        fifoRear = (fifoRear + 1) % NUM_FRAMES; 
                        fifoCount++; 
                } 


                        disk.seek(pageNum * PAGE_SIZE); //Loads the page from the Back_Store.bin into the physical memory

                        disk.readFully(memory , frameNum * PAGE_SIZE , PAGE_SIZE ); //Reads the 256 bytes corresponding to the page byte size and copies into physical memory. 

                            pageTable[pageNum] = frameNum; //updates the table 

                        if(!tlbHit) {
                            //FIFO algorithm is applied to update the TLB
                            tlbPages[nextTlbEntry] = pageNum;
                            tlbFrames[nextTlbEntry] = frameNum; 

                            nextTlbEntry = (nextTlbEntry + 1) % TLB_SIZE; 
                        }

                        

                    
            //Calulating the phyiscal address using the frame number and offset value.
                //System.out.println("Page: " + pageNum + "Frame: " + frameNum + "Offset: " + offsetNum); 
                physicalAddress = (frameNum * PAGE_SIZE) + offsetNum; 

                // TODO: replace with memory[physicalAddress] once pages are loaded into memory
               /* disk.seek(address); 
                val = disk.readByte(); 
                */

               //Reading value using physical memory
                    val = memory[physicalAddress];


                String line = "Virtual address: " + address
                            + " Physical address: " + physicalAddress
                            + " Value: " + val; //Used this to be closer in line with correct.txt and avoiding multiple prints.
                System.out.println(line);
                writer.println(line);
            }

            disk.close(); 
            //removed the closing of the file input scanner since it was causing an error, doesnt leak significant memory
        } catch (Exception e){
            System.out.println("Error has occurred: " + e.getMessage()); //slight error handling adjustment
        }

       
       /* // Statistics go to the console only, so projectOut.txt stays comparable to correct.txt
        System.out.println();
        System.out.println("Number of Translated Addresses = " + totalAddresses);
        System.out.println("Page Faults = " + pageFaults);
        System.out.println("Page Fault Rate = " + rate(pageFaults, totalAddresses));
        System.out.println("TLB Hits = " + tlbHits);
        System.out.println("TLB Hit Rate = " + rate(tlbHits, totalAddresses));
     */ //I'm leaving this commeented out because its not fully implemented and I'm not sure if we need to include it in the project
    }
     static double rate(int part, int whole) {
        if (whole == 0) {
            return 0.0;
        }
        double result = (double) part / whole;
        return Math.round(result * 1000) / 1000.0;
    }


    // Returns part/whole as a decimal rounded to 3 places (e.g. 0.244).
   // calculates the hit rate for the TLB and page table, basically a helper function to avoid code duplication
   // because the hit rate is the same formula for both the TLB and page table
    }



