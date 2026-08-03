package com.margelo.nitro.lunardatepicker.models

import com.margelo.nitro.lunardatepicker.LDP_NativeAssetSource
import java.io.Serializable

/**
 * Serializable snapshot of the Nitro-generated native asset source.
 *
 * Nitro-generated structs are not guaranteed to implement [Serializable], so
 * they must not be stored directly in Fragment arguments.
 */
data class SerializableNativeAssetSource(
  val uri: String = "",
  val width: Double? = null,
  val height: Double? = null,
  val scale: Double? = null
) : Serializable {

  constructor(source: LDP_NativeAssetSource) : this(
    uri = source.uri,
    width = source.width,
    height = source.height,
    scale = source.scale
  )

  fun toNativeAssetSource(): LDP_NativeAssetSource {
    return LDP_NativeAssetSource(uri, width, height, scale)
  }

  private companion object {
    private const val serialVersionUID: Long = 1L
  }
}
