package com.kchmytech.dogcatmousechase;

import android.graphics.Bitmap;

public class Sprite {
    static final int ORIGINAL_SPRITE_HALF_HEIGHT = 32;

    public final Bitmap bitmap;
    public final float centerToBottomOffset;

    public Sprite(Bitmap bitmap, float bottomVisibleHeight) {
        this.bitmap = bitmap;
        // The original sprites are 64x64 pixels. bottomVisibleHeight represents the number of
        // non-empty pixel rows within the lower half of the sprite. centerToBottomOffset is used
        // to sort animals by their visual bottom position when determining draw order.
        this.centerToBottomOffset = bitmap.getHeight()/2f * bottomVisibleHeight/ORIGINAL_SPRITE_HALF_HEIGHT;
    }
}
