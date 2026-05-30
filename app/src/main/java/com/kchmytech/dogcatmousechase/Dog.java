package com.kchmytech.dogcatmousechase;

import static com.kchmytech.dogcatmousechase.GameView.rectMarginX;
import static com.kchmytech.dogcatmousechase.GameView.rectMarginY;

import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Rect;

public class Dog extends Animal {
    static final int LARGE_MANAGER_INTERVAL = 600;
    static final int SMALL_MANAGER_INTERVAL = 120;

    double thetaDogCat;
    double offset;
    int offsetMultiplier;
    int managerCounter;
    int distToMouse;
    boolean toBeRemoved;
    int exitCounter;

    Dog(Resources res, int screenX, int screenY) {
        upBitmap1 = BitmapFactory.decodeResource(res, R.drawable.dog_up_a);
        upBitmap2 = BitmapFactory.decodeResource(res, R.drawable.dog_up_b);
        leftBitmap1 = BitmapFactory.decodeResource(res, R.drawable.dog_left_a);
        leftBitmap2 = BitmapFactory.decodeResource(res, R.drawable.dog_left_b);
        rightBitmap1 = BitmapFactory.decodeResource(res, R.drawable.dog_right_a);
        rightBitmap2 = BitmapFactory.decodeResource(res, R.drawable.dog_right_b);
        downBitmap1 = BitmapFactory.decodeResource(res, R.drawable.dog_down_a);
        downBitmap2 = BitmapFactory.decodeResource(res, R.drawable.dog_down_b);

        width = leftBitmap1.getWidth();
        height = leftBitmap1.getHeight();

        width = (int) (width * 1.5f);
        height = (int) (height * 1.5f);

        upBitmap1 = Bitmap.createScaledBitmap(upBitmap1, width, height, false);
        upBitmap2 = Bitmap.createScaledBitmap(upBitmap2, width, height, false);
        leftBitmap1 = Bitmap.createScaledBitmap(leftBitmap1, width, height, false);
        leftBitmap2 = Bitmap.createScaledBitmap(leftBitmap2, width, height, false);
        rightBitmap1 = Bitmap.createScaledBitmap(rightBitmap1, width, height, false);
        rightBitmap2 = Bitmap.createScaledBitmap(rightBitmap2, width, height, false);
        downBitmap1 = Bitmap.createScaledBitmap(downBitmap1, width, height, false);
        downBitmap2 = Bitmap.createScaledBitmap(downBitmap2, width, height, false);

        upSprite1 = new Sprite(upBitmap1, 24f);
        leftSprite1 = new Sprite(leftBitmap1, 17f);
        rightSprite1 = new Sprite(rightBitmap1, 17f);
        downSprite1 = new Sprite(downBitmap1, 22f);
        upSprite2 = new Sprite(upBitmap2, 24f);
        leftSprite2 = new Sprite(leftBitmap2, 16f);
        rightSprite2 = new Sprite(rightBitmap2, 16f);
        downSprite2 = new Sprite(downBitmap2, 23f);

        this.x = ((int) (screenX * 0.2f)) - (width / 2);
        this.y = (screenY / 2) - (height / 2);

        counter = 0;
        isIncreasing = true;
        motion = GameView.motionEnum.IDLE;
        centerToBottomOffset = 0f;
        thetaDogCat = 0d;
        offset = 0d;
        offsetMultiplier = 0;
        managerCounter = LARGE_MANAGER_INTERVAL;
        distToMouse = 0;
        toBeRemoved = false;
        exitCounter = 0;
    }

    Bitmap getBitmap(GameView.motionEnum direction) {
        Bitmap newBitmap;

        if (counter == 0) {
            isIncreasing = true;
        }

        if (counter == 5) {
            isIncreasing = false;
        }

        if (isIncreasing) {
            counter++;
        } else {
            counter--;
        }

        if (counter <= 2) {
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
