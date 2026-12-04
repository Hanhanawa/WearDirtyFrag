package cc.star0.wear.dirtyfrag

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.wear.compose.foundation.lazy.TransformingLazyColumnItemScope
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.lazy.TransformationSpec
import androidx.wear.compose.material3.lazy.transformedHeight

@Composable
internal fun TransformingLazyColumnItemScope.listItem(
    spec: TransformationSpec,
    minListPadding: Boolean = false,
): Modifier {
    val transformed = Modifier.transformedHeight(this, spec)
    val padded = if (minListPadding) {
        transformed.minimumVerticalContentPadding(
            ButtonDefaults.minimumVerticalListContentPadding,
        )
    } else {
        transformed
    }
    return padded.fillMaxWidth()
}

@Composable
fun ManagerIcon(drawable: Drawable?, modifier: Modifier = Modifier) {
    if (drawable == null) return
    val bitmap = remember(drawable) {
        val size = 64
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        drawable.setBounds(0, 0, size, size)
        drawable.draw(canvas)
        bmp.asImageBitmap()
    }
    Image(
        bitmap = bitmap,
        contentDescription = null,
        modifier = modifier,
    )
}
