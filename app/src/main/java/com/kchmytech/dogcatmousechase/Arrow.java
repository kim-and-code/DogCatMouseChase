package com.kchmytech.dogcatmousechase;

import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

class Arrow {
    int x, y;
    int width, height;
    Bitmap arrowBitmap, pressedArrowBitmap;
    boolean isPressed;

    Arrow(Resources res) {
        arrowBitmap = BitmapFactory.decodeResource(res, R.drawable.arrow);
        pressedArrowBitmap = BitmapFactory.decodeResource(res, R.drawable.pressed_arrow);

        width = arrowBitmap.getWidth();
        height = arrowBitmap.getHeight();

        width *= 2;
        height *= 2;

        arrowBitmap = Bitmap.createScaledBitmap(arrowBitmap, width, height, false);
        pressedArrowBitmap = Bitmap.createScaledBitmap(pressedArrowBitmap, width, height, false);

        isPressed = false;
    }
}
