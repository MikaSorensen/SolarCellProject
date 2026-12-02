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
    private LocalDateTime solarDataDateStart;
    private LocalDateTime solarDataDateEnd;
    private LocalDateTime entryDate = null;
    private int siteID;
    private int power;
    private int totalPower;
    private int offlinePower;

    // Declare and set delimiter, as we know the delimiter remains the same.
    private String DELIMITER = ",";

    public SolarDataReader() {

    }

    public SolarDataReader(LocalDateTime solarDataDateStart, LocalDateTime solarDataDateEnd) {
        this.solarDataDateStart = solarDataDateStart;
        this.solarDataDateEnd = solarDataDateEnd;
    }

    public ArrayList<SolarData> readFileAndGetData(File filePath) {

        try {
            readFile(filePath);
        }
        catch (Exception e) {
            throw new RuntimeException(e);
        }

        return solarDataList;
    }

    private void readFile(File filePath) {
        int i = 0;
        int entry = 1;
        Scanner sc;

        // Attempts to open up a stream from the file specified in filePath
        try {
            sc = new Scanner(filePath);
            sc.useDelimiter(DELIMITER);
        }
        catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }

        sc.nextLine(); // The first line of the .csv file just contains names of the fields we are accessing.
                       // We don't need that, so we skip that line.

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
    }

    private void resetFields() {
        power = 0;
        siteID = 0;
        totalPower = 0;
        offlinePower = 0;
        entryDate = null;
    }

    public void setSolarDataDateStart(LocalDateTime solarDataDateStart) {
        this.solarDataDateStart = solarDataDateStart;
    }

    public void setSolarDataDateEnd(LocalDateTime solarDataDateEnd) {
        this.solarDataDateEnd = solarDataDateEnd;
    }

    public void setSiteID(int siteID) {
        this.siteID = siteID;
    }
}
