package com.kchmytech.dogcatmousechase;

import android.graphics.Bitmap;
import android.graphics.Rect;

abstract class Animal implements Comparable<Animal> {
    int x, y;
    int width, height;
    float centerToBottomOffset;
    int counter;
    Bitmap upBitmap1, upBitmap2, leftBitmap1, leftBitmap2,
            rightBitmap1, rightBitmap2, downBitmap1, downBitmap2;
    Sprite upSprite1, upSprite2, leftSprite1, leftSprite2,
            rightSprite1, rightSprite2, downSprite1, downSprite2;
    boolean isIncreasing;
    GameView.motionEnum motion;

    abstract Bitmap getBitmap(GameView.motionEnum motion);
    abstract Rect getRect();

    @Override
    public int compareTo(Animal a) {
        return Float.compare(this.getCenterY() + this.centerToBottomOffset,
                a.getCenterY() + a.centerToBottomOffset);
    }

    int getCenterX() {
        return (x + (int) (width / 2));
    }

    int getCenterY() {
        return (y + (int) (height / 2));
    }

    Bitmap useSprite(Sprite sprite) {
        centerToBottomOffset = sprite.centerToBottomOffset;
        return sprite.bitmap;
    }
}
