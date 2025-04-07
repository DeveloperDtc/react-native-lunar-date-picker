package com.margelo.nitro.lunardatepicker
  
import com.facebook.proguard.annotations.DoNotStrip

@DoNotStrip
class LunarDatePicker : HybridLunarDatePickerSpec() {
  override fun multiply(a: Double, b: Double): Double {
    return a * b
  }
}
