package com.kchmytech.dogcatmousechase;

import android.content.res.Resources;
import android.graphics.BitmapFactory;

class LittleSquare extends Square {
    LittleSquare(Resources res, float resizeFactor) {
        bitmap = BitmapFactory.decodeResource(res, R.drawable.little_square);
        pressedBitmap = BitmapFactory.decodeResource(res, R.drawable.pressed_little_square);

        handleBitmap(resizeFactor);
    }
}
