package edu.uga.cs.sharewheels.firebaseutils;

public interface CompleteRideCallback {
    // rideCompleted is true when both the rider and the driver have confirmed the ride.
    void onConfirmed(boolean rideCompleted);
    void onFailure(String errorMessage);
}
