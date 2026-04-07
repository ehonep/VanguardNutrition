package com.vanguard.nutrition.ui.screens.barcode

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vanguard.nutrition.data.database.FoodDao
import com.vanguard.nutrition.data.model.Food
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BarcodeScannerState(
    val lastBarcode: String = "",
    val foodFound: Boolean = false,
    val notFound: Boolean = false,
    val foundFood: Food? = null,
    val isScanning: Boolean = true
)

@HiltViewModel
class BarcodeScannerViewModel @Inject constructor(
    private val foodDao: FoodDao
) : ViewModel() {

    private val _state = MutableStateFlow(BarcodeScannerState())
    val state = _state.asStateFlow()

    private var lastProcessedBarcode = ""

    fun onBarcodeDetected(barcode: String) {
        if (barcode == lastProcessedBarcode || _state.value.foodFound) return
        lastProcessedBarcode = barcode

        viewModelScope.launch {
            _state.value = _state.value.copy(lastBarcode = barcode, isScanning = false)

            val food = foodDao.findByBarcode(barcode)
            if (food != null) {
                _state.value = _state.value.copy(foodFound = true, foundFood = food, notFound = false)
            } else {
                _state.value = _state.value.copy(foodFound = true, foundFood = null, notFound = true)
            }
        }
    }

    fun resetScan() {
        lastProcessedBarcode = ""
        _state.value = BarcodeScannerState()
    }
}
