package com.mahindra.carflavours

import android.car.Car
import android.car.hardware.CarPropertyValue
import android.car.hardware.property.CarPropertyManager
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.mahindra.carflavours.ui.theme.CarFlavoursTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch


class MainActivity : ComponentActivity() {

    private lateinit var car: Car
    private  var carPropertyManager: CarPropertyManager?=null

    private val _carPropertyState = MutableStateFlow(0)
    val carPropertyState = _carPropertyState.asStateFlow()

    private val gearCallback = object : CarPropertyManager.CarPropertyEventCallback {
        override fun onChangeEvent(p0: CarPropertyValue<*>?) {
            if (p0?.propertyId == VehicleProvider().getVehicleId() ) {
                val value = p0.value as Int
                lifecycleScope.launch {
                    _carPropertyState.emit(value)
                }
                Log.d("MainActivity", "Gear changed: $carPropertyState")
            }
        }
        override fun onErrorEvent(propertyId: Int, errorCode: Int) {
            Log.e("MainActivity", "Error for property $propertyId: $errorCode")
        }
    }

    private fun registerGearCallback(vehicleId: Int) {
        carPropertyManager?.registerCallback(
            gearCallback,
            vehicleId,
            CarPropertyManager.SENSOR_RATE_ONCHANGE
        )
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        initCar()
        registerGearCallback(VehicleProvider().getVehicleId())
        setContent {

            CarFlavoursTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val mainThemeColor = colorResource(id = R.color.main_theme)
                    val variantName = stringResource(id = R.string.variant_name)
                    val canState by carPropertyState.collectAsState()

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(mainThemeColor)
                            .padding(innerPadding)
                    ) {

                        Text(text = canState.toString(), modifier = Modifier.padding(50.dp), textAlign = TextAlign.Center, fontSize = 35.sp)
                        Text(
                            text = variantName,
                            modifier = Modifier
                        )
                    }
                }
            }
        }
    }


    private fun initCar() {
        lifecycleScope.launch {
        try{
        car = Car.createCar(this@MainActivity)
        carPropertyManager = car.getCarManager(Car.PROPERTY_SERVICE) as CarPropertyManager
            Log.d("MainActivity", "Speed: , Gear: $carPropertyManager")
        val signal = carPropertyManager!!.getIntProperty(VehicleProvider().getVehicleId(), 0)
        Log.d("MainActivity", "Speed: , Gear: $signal")
    }
        catch (e:Exception){
            Log.e("CarFlavours", "Error accessing fuel level: ${e.message}")

        }}}

    override fun onDestroy() {
        super.onDestroy()
        if (carPropertyManager!=null) {
            carPropertyManager = null
        }
        if (::car.isInitialized) {
            car.disconnect()
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    CarFlavoursTheme {
        Greeting("Android")
    }
}