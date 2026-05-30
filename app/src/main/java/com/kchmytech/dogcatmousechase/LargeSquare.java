package com.kchmytech.dogcatmousechase;

import android.content.res.Resources;
import android.graphics.BitmapFactory;

class LargeSquare extends Square {
    LargeSquare(Resources res, float resizeFactor) {
        bitmap = BitmapFactory.decodeResource(res, R.drawable.large_square);
        pressedBitmap = BitmapFactory.decodeResource(res, R.drawable.pressed_large_square);

        handleBitmap(resizeFactor);
    }
}
