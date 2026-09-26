package com.margelo.nitro.lunardatepicker.models

import org.junit.Assert.assertEquals
import org.junit.Assert.assertArrayEquals
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.ObjectInputStream
import java.io.ObjectOutputStream

class ControllerConfigSerializationTest {

  @Test
  fun serializationRoundTripPreservesNativeAssetsAndHeaderGradient() {
    val original = ControllerConfig(
      borderColor = 0,
      headerGradientColors = intArrayOf(0xFF123456.toInt(), 0xFFABCDEF.toInt()),
      fromImage = SerializableNativeAssetSource("from.png", 40.0, 40.0, 2.0),
      toImage = SerializableNativeAssetSource("to.png", 42.0, 42.0, 3.0),
      closeImage = SerializableNativeAssetSource("close.png", null, null, null)
    )

    val bytes = ByteArrayOutputStream().use { buffer ->
      ObjectOutputStream(buffer).use { output -> output.writeObject(original) }
      buffer.toByteArray()
    }

    val restored = ObjectInputStream(ByteArrayInputStream(bytes)).use { input ->
      input.readObject() as ControllerConfig
    }

    assertEquals(original.fromImage, restored.fromImage)
    assertEquals(original.toImage, restored.toImage)
    assertEquals(original.closeImage, restored.closeImage)
    assertArrayEquals(original.headerGradientColors, restored.headerGradientColors)
  }
}
