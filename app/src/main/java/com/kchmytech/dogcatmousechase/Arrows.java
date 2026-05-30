package com.kchmytech.dogcatmousechase;

import static com.kchmytech.dogcatmousechase.GameView.screenRatio;

import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Matrix;

class Arrows {
    // TODO: Make fields private where possible
    int x, y;
    int sideLength;
    Arrow left, right, up, down;
    LargeSquare largeSquare;
    LittleSquare littleSquare;
    private final Arrow initialLeft, initialRight, initialUp, initialDown;
    private final LargeSquare initialLargeSquare;
    private final LittleSquare initialLittleSquare;
    private final int initialSideLength;
    private int arrowLongSide, arrowShortSide;

    Arrows(Resources res, int screenY) {
        int arrowsMargin = (int) (20 * screenRatio);
        Matrix matrix = new Matrix();

        left = new Arrow(res);
        right = new Arrow(res);
        up = new Arrow(res);
        down = new Arrow(res);
        initialLeft = new Arrow(res);
        initialRight = new Arrow(res);
        initialUp = new Arrow(res);
        initialDown = new Arrow(res);

        arrowLongSide = left.arrowBitmap.getWidth();
        arrowShortSide = left.arrowBitmap.getHeight();

        x = arrowsMargin;
        y = screenY - arrowsMargin - (2 * arrowLongSide) - arrowShortSide;

        left.x = x;
        left.y = y + arrowLongSide;

        right.x = x + arrowLongSide + arrowShortSide;
        right.y = y + arrowLongSide;

        up.x = x + arrowLongSide;
        up.y = y;

        down.x = x + arrowLongSide;
        down.y = y + arrowLongSide + arrowShortSide;

        // TODO: Use helper methods to reduce repetition
        matrix.postRotate(90);
        up.arrowBitmap = Bitmap.createBitmap(up.arrowBitmap, 0, 0,
                arrowLongSide, arrowShortSide, matrix, true);
        up.pressedArrowBitmap = Bitmap.createBitmap(up.pressedArrowBitmap, 0, 0,
                arrowLongSide, arrowShortSide, matrix, true);
        initialUp.arrowBitmap = Bitmap.createBitmap(initialUp.arrowBitmap, 0, 0,
                arrowLongSide, arrowShortSide, matrix, true);
        initialUp.pressedArrowBitmap = Bitmap.createBitmap(initialUp.pressedArrowBitmap, 0, 0,
                arrowLongSide, arrowShortSide, matrix, true);
        matrix.postRotate(90);
        right.arrowBitmap = Bitmap.createBitmap(right.arrowBitmap, 0, 0,
                arrowLongSide, arrowShortSide, matrix, true);
        right.pressedArrowBitmap = Bitmap.createBitmap(right.pressedArrowBitmap, 0, 0,
                arrowLongSide, arrowShortSide, matrix, true);
        initialRight.arrowBitmap = Bitmap.createBitmap(initialRight.arrowBitmap, 0, 0,
                arrowLongSide, arrowShortSide, matrix, true);
        initialRight.pressedArrowBitmap = Bitmap.createBitmap(initialRight.pressedArrowBitmap, 0, 0,
                arrowLongSide, arrowShortSide, matrix, true);
        matrix.postRotate(90);
        down.arrowBitmap = Bitmap.createBitmap(down.arrowBitmap, 0, 0,
                arrowLongSide, arrowShortSide, matrix, true);
        down.pressedArrowBitmap = Bitmap.createBitmap(down.pressedArrowBitmap, 0, 0,
                arrowLongSide, arrowShortSide, matrix, true);
        initialDown.arrowBitmap = Bitmap.createBitmap(initialDown.arrowBitmap, 0, 0,
                arrowLongSide, arrowShortSide, matrix, true);
        initialDown.pressedArrowBitmap = Bitmap.createBitmap(initialDown.pressedArrowBitmap, 0, 0,
                arrowLongSide, arrowShortSide, matrix, true);

        sideLength = (2 * arrowLongSide) + arrowShortSide;
        initialSideLength = sideLength;

        largeSquare = new LargeSquare(res, 2f);
        initialLargeSquare = new LargeSquare(res, 2f);
        largeSquare.x = up.x;
        largeSquare.y = left.y;

        littleSquare = new LittleSquare(res, 1f);
        initialLittleSquare = new LittleSquare(res, 1f);
        littleSquare.x = x + sideLength - littleSquare.sideLength;
        littleSquare.y = y;
    }

    void setSize(Resources res, int newSideLength) {
        float factor = ((float) newSideLength) / ((float) initialSideLength);
        int updatedNewSideLength;

        left.width = (int) (initialLeft.width * factor);
        left.height = (int) (initialLeft.height * factor);
        right.width = (int) (initialRight.width * factor);
        right.height = (int) (initialRight.height * factor);
        up.width = (int) (initialUp.width * factor);
        up.height = (int) (initialUp.height * factor);
        down.width = (int) (initialDown.width * factor);
        down.height = (int) (initialDown.height * factor);

        // Unpressed arrows
        // TODO: Use helper methods to reduce repetition
        left.arrowBitmap = Bitmap.createScaledBitmap(initialLeft.arrowBitmap,
                left.width, left.height, false);
        right.arrowBitmap = Bitmap.createScaledBitmap(initialRight.arrowBitmap,
                right.width, right.height, false);
        up.arrowBitmap = Bitmap.createScaledBitmap(initialUp.arrowBitmap,
                up.width, up.height, false);
        down.arrowBitmap = Bitmap.createScaledBitmap(initialDown.arrowBitmap,
                down.width, down.height, false);

        // Pressed arrows
        // TODO: Use helper methods to reduce repetition
        left.pressedArrowBitmap = Bitmap.createScaledBitmap(initialLeft.pressedArrowBitmap,
                left.width, left.height, false);
        right.pressedArrowBitmap = Bitmap.createScaledBitmap(initialRight.pressedArrowBitmap,
                right.width, right.height, false);
        up.pressedArrowBitmap = Bitmap.createScaledBitmap(initialUp.pressedArrowBitmap,
                up.width, up.height, false);
        down.pressedArrowBitmap = Bitmap.createScaledBitmap(initialDown.pressedArrowBitmap,
                down.width, down.height, false);

        arrowLongSide = left.arrowBitmap.getWidth();
        arrowShortSide = left.arrowBitmap.getHeight();

        updatedNewSideLength = (2 * arrowLongSide) + arrowShortSide;
        y = y + sideLength - updatedNewSideLength;

        sideLength = updatedNewSideLength;

        updateArrows();

        largeSquare.sideLength = (int) (initialLargeSquare.sideLength * factor);
        largeSquare.bitmap = Bitmap.createScaledBitmap(initialLargeSquare.bitmap, largeSquare.sideLength,
                largeSquare.sideLength, false);
        largeSquare.pressedBitmap = Bitmap.createScaledBitmap(initialLargeSquare.pressedBitmap, largeSquare.sideLength,
                largeSquare.sideLength, false);

        littleSquare.sideLength = (int) (initialLittleSquare.sideLength * factor);
        littleSquare.bitmap = Bitmap.createScaledBitmap(initialLittleSquare.bitmap, littleSquare.sideLength,
                littleSquare.sideLength, false);
        littleSquare.pressedBitmap = Bitmap.createScaledBitmap(initialLittleSquare.pressedBitmap, littleSquare.sideLength,
                littleSquare.sideLength, false);

        updateSquares();
    }

    void updatePosition(int x, int y) {
        this.x = x;
        this.y = y;
        updateArrows();
        updateSquares();
    }

    void updateArrows() {
        left.x = x;
        left.y = y + arrowLongSide;

        right.x = x + arrowLongSide + arrowShortSide;
        right.y = y + arrowLongSide;

        up.x = x + arrowLongSide;
        up.y = y;

        down.x = x + arrowLongSide;
        down.y = y + arrowLongSide + arrowShortSide;
    }

    void updateSquares() {
        largeSquare.x = up.x;
        largeSquare.y = left.y;
        littleSquare.x = x + sideLength - littleSquare.sideLength;
        littleSquare.y = y;
    }
}
