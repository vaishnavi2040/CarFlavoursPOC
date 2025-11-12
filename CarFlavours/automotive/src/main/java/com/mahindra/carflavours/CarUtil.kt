package com.mahindra.carflavours


import android.car.Car
import android.car.Car.*
import android.car.CarNotConnectedException
import android.os.Bundle
import android.util.Log
import android.car.hardware.property.CarPropertyManager
import androidx.appcompat.app.AppCompatActivity


class CarUtil : AppCompatActivity() {

    private var mCar: Car? = null
    private var mCarPropertyManager: CarPropertyManager? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mCar = createCar(this, null, CAR_WAIT_TIMEOUT_WAIT_FOREVER) { car: Car, ready: Boolean ->
            if (ready) {
                Log.d(TAG, "Successfully connected to the Car service.")
                onCarConnected(car)
            } else {
                Log.e(TAG, "Failed to connect to the Car service.")
            }
        }
    }

    private fun onCarConnected(car: Car) {
        try {
            mCarPropertyManager = car.getCarManager(PROPERTY_SERVICE) as CarPropertyManager
            readVehicleSpeed()
        } catch (e: CarNotConnectedException) {
            Log.e(TAG, "Car not connected while trying to get CarPropertyManager", e)
        }
    }

    override fun onStart() {
        super.onStart()
        if (mCar != null && !mCar!!.isConnected()) {
            mCar!!.connect()
        }
    }

    override fun onStop() {
        super.onStop()
        // 4. Disconnect from the car service to release resources.
        if (mCar != null && mCar!!.isConnected()) {
            mCar!!.disconnect()
        }
    }

    // Placeholder for a method we will implement later.
    private fun readVehicleSpeed() {
        // ...
    }

    companion object {
        private const val TAG = "CarDataActivity"
    }
}