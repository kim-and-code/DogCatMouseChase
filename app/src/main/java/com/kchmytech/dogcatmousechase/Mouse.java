package com.kchmytech.dogcatmousechase;

import static com.kchmytech.dogcatmousechase.GameView.rectMarginX;
import static com.kchmytech.dogcatmousechase.GameView.rectMarginY;

import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Rect;

public class Mouse extends Animal {
    Mouse(Resources res, int screenX, int screenY) {
        final int spriteWidthUpAndDown, spriteHeightUpAndDown;

        upBitmap1 = BitmapFactory.decodeResource(res, R.drawable.mouse_up_a);
        upBitmap2 = BitmapFactory.decodeResource(res, R.drawable.mouse_up_b);
        leftBitmap1 = BitmapFactory.decodeResource(res, R.drawable.mouse_left_a);
        leftBitmap2 = BitmapFactory.decodeResource(res, R.drawable.mouse_left_b);
        rightBitmap1 = BitmapFactory.decodeResource(res, R.drawable.mouse_right_a);
        rightBitmap2 = BitmapFactory.decodeResource(res, R.drawable.mouse_right_b);
        downBitmap1 = BitmapFactory.decodeResource(res, R.drawable.mouse_down_a);
        downBitmap2 = BitmapFactory.decodeResource(res, R.drawable.mouse_down_b);

        width = leftBitmap1.getWidth();
        height = leftBitmap1.getHeight();

        spriteWidthUpAndDown = (int) (width * 0.6f);
        spriteHeightUpAndDown = (int) (height * 0.6f);

        upBitmap1 = Bitmap.createScaledBitmap(upBitmap1, spriteWidthUpAndDown,
                spriteHeightUpAndDown, false);
        upBitmap2 = Bitmap.createScaledBitmap(upBitmap2, spriteWidthUpAndDown,
                spriteHeightUpAndDown, false);
        leftBitmap1 = Bitmap.createScaledBitmap(leftBitmap1, width, height, false);
        leftBitmap2 = Bitmap.createScaledBitmap(leftBitmap2, width, height, false);
        rightBitmap1 = Bitmap.createScaledBitmap(rightBitmap1, width, height, false);
        rightBitmap2 = Bitmap.createScaledBitmap(rightBitmap2, width, height, false);
        downBitmap1 = Bitmap.createScaledBitmap(downBitmap1, spriteWidthUpAndDown,
                spriteHeightUpAndDown, false);
        downBitmap2 = Bitmap.createScaledBitmap(downBitmap2, spriteWidthUpAndDown,
                spriteHeightUpAndDown, false);

        upSprite1 = new Sprite(upBitmap1, 18f);
        leftSprite1 = new Sprite(leftBitmap1, 12f);
        rightSprite1 = new Sprite(rightBitmap1, 12f);
        downSprite1 = new Sprite(downBitmap1, 19f);
        upSprite2 = new Sprite(upBitmap2, 18f);
        leftSprite2 = new Sprite(leftBitmap2, 13f);
        rightSprite2 = new Sprite(rightBitmap2, 13f);
        downSprite2 = new Sprite(downBitmap2, 19f);

        this.x = ((int) (screenX * 0.8)) - (width / 2);
        this.y = (screenY / 2) - (height / 2);

        counter = 0;
        isIncreasing = true;
        motion = GameView.motionEnum.IDLE;
        centerToBottomOffset = 0f;
    }

    Bitmap getBitmap(GameView.motionEnum direction) {
        Bitmap newBitmap;

        if (counter == 0) {
            isIncreasing = true;
        }

        if (counter == 3) {
            isIncreasing = false;
        }

        if (isIncreasing) {
            counter++;
        } else {
            counter--;
        }

        if (counter <= 1) {
            switch (direction) {
                case UP: {
                    return useSprite(upSprite1);
                }
                case LEFT: {
                    return useSprite(leftSprite1);
                }
                case RIGHT: {
                    return useSprite(rightSprite1);
                }
                case DOWN: {
                    return useSprite(downSprite1);
                }
                default: {
                    return useSprite(downSprite1);
                }
            }
        } else {
            switch (direction) {
                case UP: {
                    return useSprite(upSprite2);
                }
                case LEFT: {
                    return useSprite(leftSprite2);
                }
                case RIGHT: {
                    return useSprite(rightSprite2);
                }
                case DOWN: {
                    return useSprite(downSprite2);
                }
                default: {
                    return useSprite(downSprite1);
                }
            }
        }
    }

    Rect getRect() {
        return new Rect(x + rectMarginX, y + rectMarginY,
                x + width - rectMarginX, y + height - rectMarginY);
    }
}
