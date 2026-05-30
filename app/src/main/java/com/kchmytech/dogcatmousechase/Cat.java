package com.kchmytech.dogcatmousechase;

import static com.kchmytech.dogcatmousechase.GameView.rectMarginX;
import static com.kchmytech.dogcatmousechase.GameView.rectMarginY;

import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Rect;

public class Cat extends Animal {
    Bitmap upIdleBitmap, leftIdleBitmap, rightIdleBitmap, downIdleBitmap;
    Sprite upIdleSprite, leftIdleSprite, rightIdleSprite, downIdleSprite;
    private int lastMovement;

    Cat(Resources res, int screenX, int screenY) {
        final int spriteWidthUpAndDown, spriteHeightUpAndDown;
        final int spriteWidthUpAndDownIdle, spriteHeightUpAndDownIdle;

        upBitmap1 = BitmapFactory.decodeResource(res, R.drawable.cat_up_a);
        upBitmap2 = BitmapFactory.decodeResource(res, R.drawable.cat_up_b);
        leftBitmap1 = BitmapFactory.decodeResource(res, R.drawable.cat_left_a);
        leftBitmap2 = BitmapFactory.decodeResource(res, R.drawable.cat_left_b);
        rightBitmap1 = BitmapFactory.decodeResource(res, R.drawable.cat_right_a);
        rightBitmap2 = BitmapFactory.decodeResource(res, R.drawable.cat_right_b);
        downBitmap1 = BitmapFactory.decodeResource(res, R.drawable.cat_down_a);
        downBitmap2 = BitmapFactory.decodeResource(res, R.drawable.cat_down_b);

        upIdleBitmap = BitmapFactory.decodeResource(res, R.drawable.idle_cat_up);
        leftIdleBitmap = BitmapFactory.decodeResource(res, R.drawable.idle_cat_left);
        rightIdleBitmap = BitmapFactory.decodeResource(res, R.drawable.idle_cat_right);
        downIdleBitmap = BitmapFactory.decodeResource(res, R.drawable.idle_cat_down);

        width = rightBitmap1.getWidth();
        height = rightBitmap1.getHeight();

        spriteWidthUpAndDown = width;
        spriteHeightUpAndDown = height;

        spriteWidthUpAndDownIdle = (int) (spriteWidthUpAndDown * 0.8f);
        spriteHeightUpAndDownIdle = (int) (spriteHeightUpAndDown * 0.8f);

        width = (int) (width * 1.2f);
        height = (int) (height * 1.2f);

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

        upIdleBitmap = Bitmap.createScaledBitmap(upIdleBitmap, spriteWidthUpAndDownIdle,
                spriteHeightUpAndDownIdle, false);
        leftIdleBitmap = Bitmap.createScaledBitmap(leftIdleBitmap, width, height, false);
        rightIdleBitmap = Bitmap.createScaledBitmap(rightIdleBitmap, width, height, false);
        downIdleBitmap = Bitmap.createScaledBitmap(downIdleBitmap, spriteWidthUpAndDownIdle,
                spriteHeightUpAndDownIdle, false);

        upSprite1 = new Sprite(upBitmap1, 28f);
        leftSprite1 = new Sprite(leftBitmap1, 19f);
        rightSprite1 = new Sprite(rightBitmap1, 19f);
        downSprite1 = new Sprite(downBitmap1, 25f);
        upIdleSprite = new Sprite(upIdleBitmap, 31f);
        leftIdleSprite = new Sprite(upIdleBitmap, 15f);
        rightIdleSprite = new Sprite(upIdleBitmap, 15f);
        downIdleSprite = new Sprite(upIdleBitmap, 30f);
        upSprite2 = new Sprite(upBitmap2, 28f);
        leftSprite2 = new Sprite(leftBitmap2, 21f);
        rightSprite2 = new Sprite(rightBitmap2, 21f);
        downSprite2 = new Sprite(downBitmap2, 25f);

        this.x = (screenX / 2) - (width / 2);
        this.y = (screenY / 2) - (height / 2);

        lastMovement = 3;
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
                    lastMovement = 0;
                    return useSprite(upSprite1);
                }
                case LEFT: {
                    lastMovement = 1;
                    return useSprite(leftSprite1);
                }
                case RIGHT: {
                    lastMovement = 2;
                    return useSprite(rightSprite1);
                }
                case DOWN: {
                    lastMovement = 3;
                    return useSprite(downSprite1);
                }
                case IDLE: {
                    switch (lastMovement) {
                        case 0: {
                            return useSprite(upIdleSprite);
                        }
                        case 1: {
                            return useSprite(leftIdleSprite);
                        }
                        case 2: {
                            return useSprite(rightIdleSprite);
                        }
                        case 3: {
                            return useSprite(downIdleSprite);
                        }
                        default: {
                            return useSprite(downIdleSprite);
                        }
                    }
                }
                default: {
                    return useSprite(downIdleSprite);
                }
            }
        } else {
            switch (direction) {
                case UP: {
                    lastMovement = 0;
                    return useSprite(upSprite2);
                }
                case LEFT: {
                    lastMovement = 1;
                    return useSprite(leftSprite2);
                }
                case RIGHT: {
                    lastMovement = 2;
                    return useSprite(rightSprite2);
                }
                case DOWN: {
                    lastMovement = 3;
                    return useSprite(downSprite2);
                }
                case IDLE: {
                    switch (lastMovement) {
                        case 0: {
                            return useSprite(upIdleSprite);
                        }
                        case 1: {
                            return useSprite(leftIdleSprite);
                        }
                        case 2: {
                            return useSprite(rightIdleSprite);
                        }
                        case 3: {
                            return useSprite(downIdleSprite);
                        }
                        default: {
                            return useSprite(downIdleSprite);
                        }
                    }
                }
                default: {
                    return useSprite(downIdleSprite);
                }
            }
        }
    }

    Rect getRect() {
        return new Rect(x + rectMarginX, y + rectMarginY,
                x + width - rectMarginX, y + height - rectMarginY);
    }
}
