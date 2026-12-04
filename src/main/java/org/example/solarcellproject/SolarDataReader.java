package org.example.solarcellproject;

import java.io.File;
import java.io.FileNotFoundException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * Handles reading from the .csv file and arranges it into the SolarData model class. Can be accessed to get a full list
 * of SolarData model objects corresponding to the entire list.
 */
public class SolarDataReader {


    // Instance variables
    private ArrayList<SolarData> solarDataList = new ArrayList<>();
    private LocalDateTime entryDate = null;
    private int siteID;
    private int power;
    private int totalPower;
    private int offlinePower;

    // Declare and set delimiter constant, as we know the delimiter remains the same.
    private final String DELIMITER = ",";
    private final String FIRST_LINE = "_id,time,sid,total,online,offline";

    public SolarDataReader() {
    }

    /**
     * Reads from a specified file and returns an ArrayList of SolarData objects containing the file data.
     * The output is dependent on the format - and therefore the fields - being the same as the .csv file generated
     * from the solar power sites.
     * (The fields are _id (being the entry number), time (the time of the data being recorded), sid (the site
     * id), total (total power generated), online (power generated this hour), offline (power generated while
     * not being connected to the server.))
     * @param filePath Must contain a viable File object that provides a path to a .csv file.
     * @return Returns a populated ArrayList with each entry containing one line (one hour) of solar power generation
     * data.
     */
    public ArrayList<SolarData> readFileAndGetData(File filePath) {
        int linesAffected = 0;

        try {
            // If the file exists the program will read the specified file.
            if(filePath.exists()) {
                linesAffected = readFile(filePath);
            }
        }
        catch (Exception e) {
            throw new RuntimeException(e);
        }

        // Check if any lines of data have been read. If so, return the solarDataList, otherwise return null
        if(linesAffected > 0) {
            return solarDataList;
        }
        else {
            return null;
        }
    }

    /**
     * Reads the file specified and adds the data to the object ArrayList.
     * @param filePath Must contain a viable File object that provides a path to a .csv file.
     * @return Will return 0 if no lines are read, otherwise returns the number of lines read.
     * data.
     */
    private int readFile(File filePath) {
        int i = 0;
        int entry = 1;
        Scanner sc;

        // Attempts to open up a stream from the specified file
        try {
            sc = new Scanner(filePath);
            sc.useDelimiter(DELIMITER);
        }
        catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }


        // Check if the first line has different formatting compared to the file we are trying to read. If yes, return 0.
        String firstLine = sc.nextLine();
        if(!firstLine.equals(FIRST_LINE)) {
            return 0;
        }

        // If there are still lines to be read, the loop will continue
        while(sc.hasNext()) {
            try {
                // If the entry is 1, reset all fields so we are ready to store the new data
                if(entry == 1) {
                    sc.next();
                    entry++;
                    resetFields();
                }
                // If the entry is less than seven, we are still in the same line
                else if(entry < 7) {
                    try {
                        // Switch through each comma-separated field and add it to the corresponding variable.
                        switch(entry) {
                            case 2:
                                entryDate = entryDate.parse(sc.next());
                                entry++;
                                break;
                            case 3:
                                siteID = sc.nextInt();
                                entry++;
                                break;
                            case 4:
                                totalPower = sc.nextInt();
                                entry++;
                                break;
                            case 5:
                                power = sc.nextInt();
                                entry++;
                                break;
                            case 6:
                                offlinePower = sc.nextInt();
                                entry++;
                                break;
                        }
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                }
                // If we are at the 6th entry in a line, we now should have all the data we need and can add a new
                // SolarData-object to the ArrayList. We set entry to 1 because we will be reading from a new line, and
                // increment i because we have now read one line.
                if(entry == 6) {
                    solarDataList.add(new SolarData(entryDate, siteID, totalPower, power, offlinePower));
                    entry = 1;
                    i++;
                }
            }
            catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        // Close the open stream to release the handle on the file
        sc.close();
        return i;
    }

    // Resets the fields of the SolarDataReader object.
    private void resetFields() {
        power = 0;
        siteID = 0;
        totalPower = 0;
        offlinePower = 0;
        entryDate = null;
    }
}
