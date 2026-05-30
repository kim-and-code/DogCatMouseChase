package com.kchmytech.dogcatmousechase;

import android.graphics.Bitmap;

abstract class Square {
    int x, y;
    int sideLength;
    Bitmap bitmap, pressedBitmap;
    boolean isPressed;

    void handleBitmap(float resizeFactor) {
        sideLength = bitmap.getWidth();
        sideLength = (int) (sideLength * resizeFactor);

        bitmap = Bitmap.createScaledBitmap(bitmap, sideLength, sideLength, false);
        pressedBitmap = Bitmap.createScaledBitmap(pressedBitmap, sideLength, sideLength, false);
        isPressed = false;
    }
}
