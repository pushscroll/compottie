package io.github.alexzhirkevich.compottie.internal.platform

import android.os.Build
import androidx.compose.ui.geometry.MutableRect
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.nativePaint

private val androidMatrixValues = object : ThreadLocal<FloatArray>() {
    override fun initialValue() = FloatArray(9)
}

// the same as androidx.compose.ui.graphics.setFrom but without arbitrary check.
// It never writes to [matrix]: a shared matrix (IdentityMatrix) can be read by another thread at the same time.
internal fun android.graphics.Matrix.setFromInternal(matrix: Matrix) {
    val m = matrix.values
    val v = androidMatrixValues.get()!!
    v[android.graphics.Matrix.MSCALE_X] = m[Matrix.ScaleX]
    v[android.graphics.Matrix.MSKEW_X] = m[Matrix.SkewX]
    v[android.graphics.Matrix.MTRANS_X] = m[Matrix.TranslateX]
    v[android.graphics.Matrix.MSKEW_Y] = m[Matrix.SkewY]
    v[android.graphics.Matrix.MSCALE_Y] = m[Matrix.ScaleY]
    v[android.graphics.Matrix.MTRANS_Y] = m[Matrix.TranslateY]
    v[android.graphics.Matrix.MPERSP_0] = m[Matrix.Perspective0]
    v[android.graphics.Matrix.MPERSP_1] = m[Matrix.Perspective1]
    v[android.graphics.Matrix.MPERSP_2] = m[Matrix.Perspective2]
    setValues(v)
}

internal actual fun Canvas.saveLayer(rect : MutableRect, paint : Paint, flag : Int)  {
    try {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
            nativeCanvas.saveLayer(
                /* left = */ rect.left,
                /* top = */ rect.top,
                /* right = */ rect.right,
                /* bottom = */ rect.bottom,
                /* paint = */ paint.nativePaint,
                /* saveFlags = */ flag
            )
        } else {
            nativeCanvas.saveLayer(
                /* left = */ rect.left,
                /* top = */rect.top,
                /* right = */rect.right,
                /* bottom = */rect.bottom,
                /* paint = */paint.nativePaint
            )
        }
    } catch (t : ClassCastException){

    }
}
