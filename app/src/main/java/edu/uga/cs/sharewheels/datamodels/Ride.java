package edu.uga.cs.sharewheels.datamodels;

import com.google.firebase.database.Exclude;
import java.time.LocalDate;

public class Ride {
    private String rideId;

    // Storing date as type String and not LocalDate or other formats as they are not supported by FirebaseDB.
    private String date;
    private String origin;
    private String destination;
    private int rideCost;
    private String riderID = "";
    private String driverID = "";
    private Boolean riderCompletionFlag = false;
    private Boolean driverCompletionFlag = false;
    // Set once, when the ride points of this ride have been moved from the rider to the driver.
    private boolean pointsTransferred = false;

    public Ride() {
    }

    // Below constructor would be used while creating Ride offers by Drivers.
    public Ride(String rideId, String date, String origin, String destination, int rideCost, String driverID){
        this.rideId = rideId;
        this.date = date;
        this.origin = origin;
        this.destination = destination;
        this.rideCost = rideCost;
        this.driverID = driverID != null ? driverID : "";
    }

    // Below constructor would be used while creating Ride requests by Riders.
    public Ride(String rideId, String date, String origin, String destination, String riderID){
        this.rideId = rideId;
        this.date = date;
        this.origin = origin;
        this.destination = destination;
        this.riderID = riderID != null ? riderID : "";
    }

    public String getRideId() {
        return rideId;
    }

    public void setRideId(String rideId) {
        this.rideId = rideId;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getOrigin() {
        return origin;
    }

    public void setOrigin(String origin) {
        this.origin = origin;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public int getRideCost() {
        return rideCost;
    }

    public void setRideCost(int rideCost) {
        this.rideCost = rideCost;
    }

    public String getRiderID() {
        return riderID;
    }

    public void setRiderID(String riderID) {
        this.riderID = riderID != null ? riderID : "";
    }

    public String getDriverID() {
        return driverID;
    }

    public void setDriverID(String driverID) {
        this.driverID = driverID != null ? driverID : "";
    }

    public Boolean getRiderCompletionFlag() {
        return riderCompletionFlag;
    }

    public void setRiderCompletionFlag(Boolean riderCompletionFlag) {
        this.riderCompletionFlag = riderCompletionFlag;
    }

    public Boolean getDriverCompletionFlag() {
        return driverCompletionFlag;
    }

    public void setDriverCompletionFlag(Boolean driverCompletionFlag) {
        this.driverCompletionFlag = driverCompletionFlag;
    }

    public boolean isPointsTransferred() {
        return pointsTransferred;
    }

    public void setPointsTransferred(boolean pointsTransferred) {
        this.pointsTransferred = pointsTransferred;
    }

    // The methods below describe the state of a ride. They are excluded from the database,
    // because the state follows from the fields above.

    // Pending: an offer without a rider yet, or a request without a driver yet.
    @Exclude
    public boolean isPending() {
        return riderID.isEmpty() || driverID.isEmpty();
    }

    // Completed: both the rider and the driver have confirmed that the ride took place.
    @Exclude
    public boolean isCompleted() {
        return !isPending() && Boolean.TRUE.equals(riderCompletionFlag) && Boolean.TRUE.equals(driverCompletionFlag);
    }

    // Active: accepted, but not yet confirmed by both sides.
    @Exclude
    public boolean isActive() {
        return !isPending() && !isCompleted();
    }

    // True if the given user has already confirmed this ride.
    @Exclude
    public boolean hasConfirmed(String userID) {
        if (userID.equals(riderID)) {
            return Boolean.TRUE.equals(riderCompletionFlag);
        }
        if (userID.equals(driverID)) {
            return Boolean.TRUE.equals(driverCompletionFlag);
        }
        return false;
    }

}
