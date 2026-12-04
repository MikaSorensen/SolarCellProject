package org.example.solarcellproject;

import java.time.LocalDateTime;

/**
 * A class to contain data about solar power production in solar cell sites,
 * distinguishable by their unique site IDs (sid).
 */
public class SolarData {

    private int sid;
    private LocalDateTime solarDate;
    private int totalPower;
    private int power;
    private int offlinePower;
    private int relationBetweenWattsAndKiloWatts = 1000;

    /**
     * When creating an object of the SolarData class, all information about production must be provided (accumulated
     * power production (total power) and power
     * @param solarDate The date and time for the power production data.
     * @param sid The ID of the solar power site.
     * @param totalPower The accumulated power produced until this point.
     * @param power The power produced this hour.
     * @param offlinePower The power produced while offline (an average of power production divided by offline hours)
     */
    public SolarData(LocalDateTime solarDate, int sid, int totalPower, int power, int offlinePower) {
        this.solarDate = solarDate;
        this.sid = sid;
        this.totalPower = totalPower;
        this.power = power;
        this.offlinePower = offlinePower;
    }

    /**
     * @return The site id for the given hourly production data.
     */
    public int getSID() {
        return sid;
    }

    /**
     * @return Date and time for the production data.
     */
    public LocalDateTime getSolarDate() {
        return solarDate;
    }

    /**
     * @return Total power produced for the given site at the corresponding time slot.
     */
    public int getTotalPower() {
        return totalPower / relationBetweenWattsAndKiloWatts;
    }

    /**
     * @return The amount of power (Wh) produced in a given hour
     */
    public int getSolarPower() {
        return power / relationBetweenWattsAndKiloWatts;
    }

    /**
     * @return The amount of power (Wh) produced in a given hour, where the site is not connected to the server.
     */
    public int getSolarOfflinePower() {
        return offlinePower / relationBetweenWattsAndKiloWatts;
    }
}
