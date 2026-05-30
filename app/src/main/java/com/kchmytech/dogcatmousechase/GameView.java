package com.kchmytech.dogcatmousechase;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.view.MotionEvent;
import android.view.SurfaceView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.Random;

public class GameView extends SurfaceView implements Runnable {
    static float screenRatioX, screenRatioY, screenRatio;
    static int rectMargin, rectMarginX, rectMarginY;
    // TODO: Should this be final?
    private static int margin;

    enum motionEnum {IDLE, LEFT, RIGHT, UP, DOWN};
    private Thread thread;
    private Bitmap lawn;
    private LinkedList<Dog> dogs;
    final Dog firstDog;
    private Dog closestDog;
    private Dog threateningDog;
    private final Cat cat;
    private final Mouse mouse;
    private final Paint paint, gameOverPaint, circlePaint, scorePaint;
    private final Random random;
    private final Arrows arrows;
    private final int screenX, screenY;
    private final int catSpeed, dogSpeed;
    private int mouseSpeed;
    private double mouseAngle;
    private float touchX, touchY;
    private float dragDx, dragDy;
    private float initialTouchX, initialTouchY;
    private int initialArrowSideLength;
    private final int minimumMouseMovementInterval;
    private final Rect textBounds;
    private final float scoreTextSize;
    private int textX, textY;
    private int score;
    private int scoreTextCounter;
    private int dogCounter;
    private int mouseInTroubleCounter;
    private int dogSortCounter;
    private int mouseMovementCounter;
    private boolean isRunning;
    private boolean isMoving;
    private boolean isResizing;
    private boolean isGameOver;
    private boolean isMouseIgnoringCat;
    private boolean dogTooCloseToMouse;
    private boolean mouseCaught;
    // TODO: Should this be final?
    private SharedPreferences prefs;
    // TODO: should this be final?
    private GameActivity gameActivity;

    public GameView(GameActivity gameActivity, int screenX, int screenY) {
        super(gameActivity);

        rectMargin = 60;

        prefs = gameActivity.getSharedPreferences("game", Context.MODE_PRIVATE);

        this.gameActivity = gameActivity;

        this.screenX = screenX;
        this.screenY = screenY;

        screenRatioX = screenX / 2138f;
        screenRatioY = screenY / 1080f;

        screenRatio = (screenRatioX + screenRatioY) / 2f;

        catSpeed = (int) (20 * screenRatio);
        dogSpeed = (int) (10 * screenRatio);
        mouseSpeed = (int) (10 * screenRatio);

        margin = 0;

        lawn = BitmapFactory.decodeResource(getResources(), R.drawable.lawn);
        lawn = Bitmap.createScaledBitmap(lawn, screenX, screenY, false);

        cat = new Cat(getResources(), screenX, screenY);
        firstDog = new Dog(getResources(), screenX, screenY);
        mouse = new Mouse(getResources(), screenX, screenY);

        closestDog = firstDog;
        threateningDog = firstDog;

        arrows = new Arrows(getResources(), screenY);
        initialArrowSideLength = arrows.sideLength;

        paint = new Paint();
        paint.setTextSize(128f);
        paint.setColor(Color.WHITE);

        gameOverPaint = new Paint();
        gameOverPaint.setTextSize(256f * screenRatio);
        gameOverPaint.setColor(Color.BLACK);

        circlePaint = new Paint();
        circlePaint.setStyle(Paint.Style.STROKE);
        circlePaint.setStrokeWidth(15);
        circlePaint.setColor(Color.YELLOW);
        circlePaint.setAlpha(128);
        circlePaint.setStyle(Paint.Style.FILL);

        scorePaint = new Paint();
        scoreTextSize = 64f;
        scorePaint.setTextSize(scoreTextSize);
        scorePaint.setColor(Color.BLACK);

        random = new Random();

        mouseMovementCounter = 45;

        cat.motion = motionEnum.IDLE;

        mouseAngle = 0d;
        mouse.motion = angleToMotionEnum(mouseAngle);
        isMouseIgnoringCat = false;
        dogTooCloseToMouse = false;
        mouseCaught = false;
        minimumMouseMovementInterval = 30;
        mouseInTroubleCounter = minimumMouseMovementInterval;

        dogs = new LinkedList<Dog>();
        dogs.add(firstDog);
        dogCounter = 0;
        dogSortCounter = 0;

        scoreTextCounter = 0;
        textX = 0;
        textY = 0;
        score = 0;

        touchX = 0;
        touchY = 0;
        dragDx = 0;
        dragDy = 0;
        isMoving = false;
        isResizing = false;
        initialTouchX = 0;
        initialTouchY = 0;

        isGameOver = false;
        textBounds = new Rect();

        rectMarginX = (int) (rectMargin * screenRatioX);
        rectMarginY = (int) (rectMargin * screenRatioY);
    }

    @Override
    public void run() {
        while (isRunning) {
            update();
            draw();
            sleep();
        }
    }

    // TODO: Extract logic into separate update methods
    private void update() {
        int catCenterX;
        int catCenterY;
        int mouseCenterX;
        int mouseCenterY;
        LinkedList<Dog> newDogList = new LinkedList<Dog>();
        int removalIndex = -1;
        double distCatMouseDouble;
        float distCatMouseFloat;
        float veryClose = 150 * screenRatio;
        float close = 300 * screenRatio;
        float far = (float) (0.5 * screenX);
        float veryFar = (float) (0.75 * screenX);
        float minDist;
        int mouseIncrementX;
        int mouseIncrementY;

        // Tracks when to spawn the next dog
        dogCounter++;
        // Is reset upon direction adjustment
        mouseMovementCounter++;
        // Is reset when the mouse reaches the edge of the lawn, gets very close to the cat, or
        // starts running away from a different dog.
        // Used to control the mouse's escape behavior from dogs.
        mouseInTroubleCounter++;

        dogTooCloseToMouse = false;

        // Spawn a new dog every 200 update cycles
        if (dogCounter >= 200) {
            Dog newDog = new Dog(getResources(), screenX, screenY);
            int chosenQuadrant;

            // 0: top left, 1: top right, 2: bottom left, 3: bottom right
            boolean[] occupiedQuadrantsBoolean = {false, false, false, false};
            ArrayList<Integer> occupiedQuadrantsArrayList;

            // TODO: Extract quadrant detection into a reusable method
            // Get the cat's and mouse's quadrants
            if (cat.getCenterX() < (screenX / 2)) {
                if (cat.getCenterY() < (screenY / 2)) {
                    occupiedQuadrantsBoolean[0] = true;
                } else {
                    occupiedQuadrantsBoolean[2] = true;
                }
            } else if (cat.getCenterY() < (screenY / 2)) {
                occupiedQuadrantsBoolean[1] = true;
            } else {
                occupiedQuadrantsBoolean[3] = true;
            }
            if (mouse.getCenterX() < (screenX / 2)) {
                if (mouse.getCenterY() < (screenY / 2)) {
                    occupiedQuadrantsBoolean[0] = true;
                } else {
                    occupiedQuadrantsBoolean[2] = true;
                }
            } else if (mouse.getCenterY() < (screenY / 2)) {
                occupiedQuadrantsBoolean[1] = true;
            } else {
                occupiedQuadrantsBoolean[3] = true;
            }

            // Choose one of the remaining quadrants for the new dog
            occupiedQuadrantsArrayList = new ArrayList<Integer>();
            for (int i = 0; i < 4; i ++) {
                if (!occupiedQuadrantsBoolean[i]) {
                    occupiedQuadrantsArrayList.add(i);
                }
            }
            chosenQuadrant = occupiedQuadrantsArrayList.get(
                    random.nextInt(occupiedQuadrantsArrayList.size()));
            switch (chosenQuadrant) {
                case 0: {
                    newDog.x = -newDog.width;
                    newDog.y = -newDog.height;
                    break;
                }
                case 1: {
                    newDog.x = screenX;
                    newDog.y = -newDog.height;
                    break;
                }
                case 2: {
                    newDog.x = -newDog.width;
                    newDog.y = screenY;
                    break;
                }
                case 3: {
                    newDog.x = screenX;
                    newDog.y = screenY;
                    break;
                }
                default: {
                    newDog.x = (screenX / 2) - (newDog.width / 2);
                    newDog.y = (screenY / 2) - (newDog.height / 2);
                    break;
                }
            }
            dogs.add(newDog);
            dogCounter = 0;
        }

        // When the cat catches the mouse, the mouse reappears in the opposite corner,
        // the score text appears above the cat, and one dog is removed if at least two exist.
        // TODO: Respawn the mouse in a random unoccupied corner
        if (Rect.intersects(cat.getRect(), mouse.getRect())) {
            if (cat.getCenterX() < (screenX / 2)) {
                if (cat.getCenterY() < (screenY / 2)) {
                    mouse.x = screenX - margin - mouse.width;
                    mouse.y = screenY - margin - mouse.height;
                } else {
                    mouse.x = screenX - margin - mouse.width;
                    mouse.y = margin;
                }
            } else {
                if (cat.getCenterY() < (screenY / 2)) {
                    mouse.x = margin;
                    mouse.y = screenY - margin - mouse.height;
                } else {
                    mouse.x = margin;
                    mouse.y = margin;
                }
            }
            mouseCaught = true;
            textX = cat.getCenterX();
            textY = cat.getCenterY();
            score++;

            // If there are at least two dogs remove one of them
            if (dogs.size() > 1) {
                int pendingRemovalIndex = 0;
                // Dogs near the edge were likely spawned recently. Avoid removing newly spawned
                // dogs.
                for (int i = (dogs.size() - 1); i > -1; i--) {
                    int dogWidth = dogs.get(i).width;
                    int dogHeight = dogs.get(i).height;
                    if (Rect.intersects(dogs.get(i).getRect(), new Rect(dogWidth, dogHeight,
                            screenX - dogWidth, screenY - dogHeight))) {
                        if (!dogs.get(i).toBeRemoved) {
                            pendingRemovalIndex = i;
                            break;
                        }
                    }
                }
                dogs.get(pendingRemovalIndex).toBeRemoved = true;
            }
        }

        // Cat movement
        switch(cat.motion) {
            case LEFT:
                cat.x -= catSpeed;
                break;
            case RIGHT:
                cat.x += catSpeed;
                break;
            case UP:
                cat.y -= catSpeed;
                break;
            case DOWN:
                cat.y += catSpeed;
                break;
            case IDLE:
                break;
        }

        // Keep the cat within the lawn bounds
        if (cat.x < margin) {
            cat.x = margin;
        }
        if (cat.x > screenX - cat.width - margin) {
            cat.x = screenX - cat.width - margin;
        }
        if (cat.y < margin) {
            cat.y = margin;
        }
        if (cat.y > screenY - cat.height - margin) {
            cat.y = screenY - cat.height - margin;
        }

        // Get the cat's and mouse's center coordinates
        catCenterX = cat.getCenterX();
        catCenterY = cat.getCenterY();
        mouseCenterX = mouse.getCenterX();
        mouseCenterY = mouse.getCenterY();

        // Get the distance between each dog and the mouse
        for (int i = 0; i < dogs.size(); i++) {
            double distDogMouseDouble = dist(dogs.get(i).getCenterX(), dogs.get(i).getCenterY(),
                    mouseCenterX, mouseCenterY);
            dogs.get(i).distToMouse = (int) distDogMouseDouble;
        }

        // Sort the dogs by distance from the mouse
        // TODO: Use List.sort instead of Collections.sort
        // TODO: There is no need to sort the dogs at all; just find the closest dog
        if (dogSortCounter >= 200) {
            Collections.sort(dogs, new Comparator<Dog>() {
                @Override
                public int compare(Dog d1, Dog d2) {
                    // TODO: Use this approach consistently throughout the whole project
                    return Integer.compare(d1.distToMouse, d2.distToMouse);
                }
            });
            dogSortCounter = 0;
        }

        // Reorder the dogs to help manage overlapping movement. The first dog is the one closest
        // to the mouse. Each subsequent dog is the one closest to the previous dog in the
        // reordered list.
        newDogList.addLast(dogs.get(0));
        dogs.remove(0);
        while (!dogs.isEmpty()) {
            double minDogDist = screenX + screenY;
            int closestDogIndex = 0;
            for (int i = 0; i < dogs.size(); i++) {
                double currentDogDist = dist(newDogList.getLast().getCenterX(),
                        newDogList.getLast().getCenterY(), dogs.get(i).getCenterX(),
                        dogs.get(i).getCenterY());
                if (currentDogDist < minDogDist) {
                    minDogDist = currentDogDist;
                    closestDogIndex = i;
                }
            }
            newDogList.addLast(dogs.get(closestDogIndex));
            dogs.remove(closestDogIndex);
        }
        dogs = newDogList;

        // Dog movement
        for (int i = 0; i < dogs.size(); i++) {
            int dogIncrementX;
            int dogIncrementY;
            int deltaXDogCat = catCenterX - dogs.get(i).getCenterX();
            int deltaYDogCat = catCenterY - dogs.get(i).getCenterY();

            if (dogs.get(i).toBeRemoved) {
                dogs.get(i).exitCounter++;
            }

            // After a certain amount of time (LARGE_MANAGER_INTERVAL) the dog's direction of
            // movement offset is reset to zero
            dogs.get(i).managerCounter++;
            if (dogs.get(i).managerCounter >= Dog.LARGE_MANAGER_INTERVAL) {
                dogs.get(i).offsetMultiplier = 0;
                dogs.get(i).offset = 0d;
                dogs.get(i).managerCounter = 0;
            }

            // Get the direction from the dog to the cat
            dogs.get(i).thetaDogCat = Math.atan2(deltaYDogCat, deltaXDogCat);

            if (dogs.get(i).offsetMultiplier != 0) {
                dogs.get(i).thetaDogCat += dogs.get(i).offset;
            }
            dogs.get(i).thetaDogCat = positiveAndLessThan2Pi(dogs.get(i).thetaDogCat);
            dogs.get(i).motion = angleToMotionEnum(dogs.get(i).thetaDogCat);

            // Manage overlapping dogs
            if (i > 0) {
                // Periodically (SMALL_MANAGER_INTERVAL) check for overlapping dogs and adjust
                // their movement directions to separate them.
                if (dogs.get(i).managerCounter >= Dog.SMALL_MANAGER_INTERVAL) {
                    if (Rect.intersects(dogs.get(i).getRect(), dogs.get(i - 1).getRect())) {
                        double thetaPreviousDog = dogs.get(i - 1).thetaDogCat;
                        int dogDogDeltaX = dogs.get(i).getCenterX() - dogs.get(i - 1).getCenterX();
                        int dogDogDeltaY = dogs.get(i).getCenterY() - dogs.get(i - 1).getCenterY();
                        double thetaDogDog = Math.atan2(dogDogDeltaY, dogDogDeltaX);
                        thetaDogDog = positiveAndLessThan2Pi(thetaDogDog);
                        // Make overlapping dogs move slightly away from each other so they diverge
                        // instead of crossing paths.
                        if (thetaPreviousDog < Math.PI) {
                            if ((thetaDogDog > thetaPreviousDog)
                                    && (thetaDogDog < (thetaPreviousDog + Math.PI))) {
                                dogs.get(i).offsetMultiplier = dogs.get(i - 1).offsetMultiplier + 1;
                            } else if ((thetaDogDog == thetaPreviousDog)
                                    || (thetaDogDog == (thetaPreviousDog + Math.PI))) {
                                dogs.get(i).offsetMultiplier = dogs.get(i - 1).offsetMultiplier
                                        + (random.nextBoolean() ? 1 : -1);
                            } else {
                                dogs.get(i).offsetMultiplier = dogs.get(i - 1).offsetMultiplier - 1;
                            }
                        } else {
                            if ((thetaDogDog < thetaPreviousDog)
                                    && (thetaDogDog > (thetaPreviousDog - Math.PI))) {
                                dogs.get(i).offsetMultiplier = dogs.get(i - 1).offsetMultiplier - 1;
                            } else if ((thetaDogDog == thetaPreviousDog)
                                    || (thetaDogDog == (thetaPreviousDog - Math.PI))) {
                                dogs.get(i).offsetMultiplier = dogs.get(i - 1).offsetMultiplier
                                        + (random.nextBoolean() ? 1 : -1);
                            } else {
                                dogs.get(i).offsetMultiplier = dogs.get(i - 1).offsetMultiplier + 1;
                            }
                        }
                        // Remove the previous offset before applying the updated one
                        dogs.get(i).thetaDogCat -= dogs.get(i).offset;
                        // Update the offset
                        dogs.get(i).offset = offsetMultiplierToOffset(dogs.get(i).offsetMultiplier);
                        // Apply the updated offset
                        dogs.get(i).thetaDogCat += dogs.get(i).offset;
                        dogs.get(i).thetaDogCat = positiveAndLessThan2Pi(dogs.get(i).thetaDogCat);
                        dogs.get(i).motion = angleToMotionEnum(dogs.get(i).thetaDogCat);
                        dogs.get(i).managerCounter = 0;
                    }
                }
            }

            // Dog movement
            dogIncrementX = (int) (dogSpeed * Math.cos(dogs.get(i).thetaDogCat));
            dogIncrementY = (int) (dogSpeed * Math.sin(dogs.get(i).thetaDogCat));
            dogs.get(i).x += dogIncrementX;
            dogs.get(i).y += dogIncrementY;

            // Keep the dog within the lawn bounds. If a dog reaches the edge of the lawn,
            // reset its movement offset.
            if (dogs.get(i).x < margin) {
                dogs.get(i).x = margin;
                dogs.get(i).offsetMultiplier = 0;
                dogs.get(i).offset = 0d;
            }
            if (dogs.get(i).x > screenX - dogs.get(i).width - margin) {
                dogs.get(i).x = screenX - dogs.get(i).width - margin;
                dogs.get(i).offsetMultiplier = 0;
                dogs.get(i).offset = 0d;
            }
            if (dogs.get(i).y < margin) {
                dogs.get(i).y = margin;
                dogs.get(i).offsetMultiplier = 0;
                dogs.get(i).offset = 0d;
            }
            if (dogs.get(i).y > screenY - dogs.get(i).height - margin) {
                dogs.get(i).y = screenY - dogs.get(i).height - margin;
                dogs.get(i).offsetMultiplier = 0;
                dogs.get(i).offset = 0d;
            }
        }

        for (int i = 0; i < dogs.size(); i++) {
            if (dogs.get(i).exitCounter >= 40) {
                removalIndex = i;
                break;
            }
        }
        if (removalIndex >= 0) {
            dogs.remove(removalIndex);
        }

        // -------------------- The mouse's escape --------------------

        // Get the distance between the cat and the mouse
        distCatMouseDouble = dist(catCenterX, catCenterY, mouseCenterX, mouseCenterY);
        distCatMouseFloat = (float) distCatMouseDouble;

        // Find the dog closest to the mouse and save the corresponding distance
        minDist = dogs.get(0).distToMouse;
        for (int i = 1; i < dogs.size(); i++) {
            if (dogs.get(i).distToMouse < minDist) {
                closestDog = dogs.get(i);
                minDist = dogs.get(i).distToMouse;
            }
        }

        // When a dog gets very close to the mouse, it becomes the threatening dog, which affects
        // the mouse's movement. To keep the mouse's movement stable, switching to a different
        // threatening dog can only happen after a minimum interval.
        if (minDist < veryClose) {
            if (threateningDog == null) {
                threateningDog = closestDog;
            }
            if (closestDog != threateningDog) {
                if (mouseInTroubleCounter >= minimumMouseMovementInterval) {
                    threateningDog = closestDog;
                    dogTooCloseToMouse = true;
                    mouseInTroubleCounter = 0;
                } else if ((dist(threateningDog.getCenterX(), threateningDog.getCenterY(),
                        mouseCenterX, mouseCenterY)) < veryClose) {
                    dogTooCloseToMouse = true;
                } else {
                    threateningDog = null;
                    // dogTooCloseToMouse remains false even though there is a dog that is
                    // very close
                }
            } else {
                dogTooCloseToMouse = true;
            }
        } else {
            threateningDog = null;
        }

        // The closer the cat gets to the mouse, the faster the mouse moves. There are three stages.
        if (distCatMouseFloat > veryFar) {
            mouseSpeed = (int) (8 * screenRatio);
        } else if (distCatMouseFloat > far) {
            mouseSpeed = (int) (10 * screenRatio);
        } else {
            mouseSpeed = (int) (12 * screenRatio);
        }

        // When the mouse changes direction to avoid the cat, isMouseIgnoringCat is set to true.
        // Until a certain interval has passed, the mouse cannot change direction in response to
        // the cat again. However, it can still react to other situations.
        if (mouseMovementCounter >= 10) {
            isMouseIgnoringCat = false;
        }

        // The mouse can adjust its movement direction in response to any of the following:
        // - enough time has passed since the last direction change
        // - the mouse reaches the edge of the lawn
        // - the cat gets too close
        // - dogTooCloseToMouse is true

        directionAdjustment:
        if ((mouseMovementCounter >= 60) || (mouse.x <= margin) ||
                (mouse.x >= (screenX - margin - mouse.width)) ||
                (mouse.y <= margin) || (mouse.y >= (screenY - margin - mouse.height)) ||
                ((distCatMouseFloat < close) && !isMouseIgnoringCat) || (dogTooCloseToMouse)) {
            int forbiddenAngle;
            ArrayList<Double> angleIncrements = new ArrayList<Double>();
            double[] angles;
            double[] rayLengths;
            double sumRayLengths = 0;
            float randomFloat = random.nextFloat();
            int selectedRayIndex = 0;
            double cumProbabilityDouble = 0;

            // Calculate the direction from the cat to the mouse and vice versa
            int catMouseDeltaX = mouseCenterX - catCenterX;
            int catMouseDeltaY = mouseCenterY - catCenterY;
            double thetaCatMouse = Math.atan2(catMouseDeltaY, catMouseDeltaX);
            double thetaMouseCat;

            thetaCatMouse = positiveAndLessThan2Pi(thetaCatMouse);

            thetaMouseCat = ((thetaCatMouse + Math.PI));
            thetaMouseCat = positiveAndLessThan2Pi(thetaMouseCat);

            mouseMovementCounter = 0;

            // The mouse's forbidden movement angle increases as the cat gets closer.
            if (distCatMouseFloat < close) {
                forbiddenAngle = 90;
                isMouseIgnoringCat = true;
            } else {
                forbiddenAngle = 45;
            }

            // As long as the dog is too close to the mouse the mouse's direction of movement
            // coincides with the dog's direction of movement. However, if the cat is too close to
            // the mouse as well, the mouse will flee in the opposite direction.
            if (dogTooCloseToMouse) {
                int dogMouseDeltaX = mouseCenterX - threateningDog.getCenterX();
                int dogMouseDeltaY = mouseCenterY - threateningDog.getCenterY();
                double thetaDogMouse = (Math.atan2(dogMouseDeltaY, dogMouseDeltaX));
                thetaDogMouse = positiveAndLessThan2Pi(thetaDogMouse);
                mouseAngle = thetaDogMouse;
                mouse.motion = angleToMotionEnum(mouseAngle);
                dogTooCloseToMouse = false;

                if (distCatMouseFloat < veryClose) {
                    mouseAngle = thetaCatMouse;
                    mouseInTroubleCounter = 0;
                }

                // No further direction adjustment calculations needed
                break directionAdjustment;
            }

            // Create a set of rays around the mouse sparing the direction toward the cat
            for (int i = forbiddenAngle; i <= (360 - forbiddenAngle); i += 45) {
                double newAngle = i * Math.PI / 180;
                angleIncrements.add(newAngle);
            }

            angles = new double[angleIncrements.size()];
            rayLengths = new double[angleIncrements.size()];

            // Rays are limited by the lawn boundaries. Calculate each ray length and the total
            // length of all rays.
            for (int i = 0; i < angles.length; i++) {
                // No need to use positiveAndLessThan2Pi here, as thetaMouseCat is positive anyway
                // at this point: so only "lessThan2Pi" is needed, which is done manually here
                double angle = (thetaMouseCat + angleIncrements.get(i)) % (2 * Math.PI);
                double rayLength = calcRayLength(angle, mouseCenterX, mouseCenterY,
                        screenX, screenY);

                angles[i] = angle;
                rayLengths[i] = rayLength;
                sumRayLengths += rayLength;
            }

            // The longer a ray is, the more likely the mouse is to move in that direction.
            for (int i = 0; i < angles.length; i++) {
                float cumProbabilityFloat;
                double probability = rayLengths[i] / sumRayLengths;

                if (i != (angles.length - 1)) {
                    cumProbabilityDouble += probability;
                } else {
                    cumProbabilityDouble = 1.0d;
                }

                cumProbabilityFloat = (float) cumProbabilityDouble;
                if (randomFloat < cumProbabilityFloat) {
                    selectedRayIndex = i;
                    break;
                }
            }
            mouseAngle = angles[selectedRayIndex];
            mouse.motion = angleToMotionEnum(mouseAngle);
        }

        // Mouse movement
        mouseIncrementX = (int) (mouseSpeed * Math.cos(mouseAngle));
        mouseIncrementY = (int) (mouseSpeed * Math.sin(mouseAngle));
        mouse.x += mouseIncrementX;
        mouse.y += mouseIncrementY;

        // Keep the mouse within the lawn bounds
        if (mouse.x < margin) {
            mouse.x = margin;
            mouseInTroubleCounter = 0;
        }
        if (mouse.x > screenX - mouse.width - margin) {
            mouse.x = screenX - mouse.width - margin;
            mouseInTroubleCounter = 0;
        }
        if (mouse.y < margin) {
            mouse.y = margin;
            mouseInTroubleCounter = 0;
        }
        if (mouse.y > screenY - mouse.height - margin) {
            mouse.y = screenY - mouse.height - margin;
            mouseInTroubleCounter = 0;
        }

        // Game over
        for (int i = 0; i < dogs.size(); i++) {
            if (Rect.intersects(dogs.get(i).getRect(), cat.getRect())) {
                isGameOver = true;
                return;
            }
        }
    }

    private void draw() {
        if (getHolder().getSurface().isValid()) {
            Canvas canvas = getHolder().lockCanvas();
            ArrayList<Animal> animals = new ArrayList<Animal>();
            String scoreText = String.valueOf(score);
            float scoreTextMargin = 45f;

            canvas.drawBitmap(lawn, 0, 0, paint);

            animals.add(cat);
            animals.add(mouse);
            animals.addAll(dogs);
            Collections.sort(animals);

            for (int i = 0; i < dogs.size(); i++) {
                if (dogs.get(i).toBeRemoved) {
                    canvas.drawCircle(dogs.get(i).getCenterX(), dogs.get(i).getCenterY(),
                            (dogs.get(i).width + dogs.get(i).height)/4f +
                                    ((dogs.get(i).exitCounter % 6) * 5f), circlePaint);
                }
            }

            for (int i = 0; i < animals.size(); i++) {
                Bitmap currentAnimalBitmap =
                        animals.get(i).getBitmap(animals.get(i).motion);
                canvas.drawBitmap(currentAnimalBitmap,
                        animals.get(i).getCenterX()
                                - (currentAnimalBitmap.getWidth() / 2f),
                        animals.get(i).getCenterY()
                                - (currentAnimalBitmap.getHeight() / 2f), paint);
            }

            // TODO: Extract this into a method
            if (arrows.up.isPressed) {
                canvas.drawBitmap(arrows.up.pressedArrowBitmap, arrows.up.x, arrows.up.y, paint);
            } else {
                canvas.drawBitmap(arrows.up.arrowBitmap, arrows.up.x, arrows.up.y, paint);
            }
            if (arrows.left.isPressed) {
                canvas.drawBitmap(arrows.left.pressedArrowBitmap, arrows.left.x, arrows.left.y,
                        paint);
            } else {
                canvas.drawBitmap(arrows.left.arrowBitmap, arrows.left.x, arrows.left.y, paint);
            }
            if (arrows.right.isPressed) {
                canvas.drawBitmap(arrows.right.pressedArrowBitmap, arrows.right.x, arrows.right.y,
                        paint);
            } else {
                canvas.drawBitmap(arrows.right.arrowBitmap, arrows.right.x, arrows.right.y, paint);
            }
            if (arrows.down.isPressed) {
                canvas.drawBitmap(arrows.down.pressedArrowBitmap, arrows.down.x, arrows.down.y,
                        paint);
            } else {
                canvas.drawBitmap(arrows.down.arrowBitmap, arrows.down.x, arrows.down.y, paint);
            }
            if (arrows.largeSquare.isPressed) {
                canvas.drawBitmap(arrows.largeSquare.pressedBitmap,
                        arrows.largeSquare.x, arrows.largeSquare.y, paint);
            } else {
                canvas.drawBitmap(arrows.largeSquare.bitmap,
                        arrows.largeSquare.x, arrows.largeSquare.y, paint);
            }
            if (arrows.littleSquare.isPressed) {
                canvas.drawBitmap(arrows.littleSquare.pressedBitmap,
                        arrows.littleSquare.x, arrows.littleSquare.y, paint);
            } else {
                canvas.drawBitmap(arrows.littleSquare.bitmap,
                        arrows.littleSquare.x, arrows.littleSquare.y, paint);
            }

            // score text
            // TODO: Move score text animation logic to update()
            if (mouseCaught) {
                textY -= (3 * screenRatioY);
                canvas.drawText(String.valueOf(score), textX, textY, paint);
                scoreTextCounter++;
            }
            if (scoreTextCounter > 60) {
                scoreTextCounter = 0;
                mouseCaught = false;
            }

            canvas.drawText(scoreText, screenX - scorePaint.measureText(scoreText) -
                    (1.5f * scoreTextMargin), scoreTextSize + scoreTextMargin, scorePaint);

            if (isGameOver) {
                String gameOverText = "Game Over";
                isRunning = false;
                gameOverPaint.getTextBounds(
                        gameOverText, 0, gameOverText.length(), textBounds);
                canvas.drawText(gameOverText, (screenX / 2f) - textBounds.exactCenterX(),
                        (screenY / 2f) - textBounds.exactCenterY(), gameOverPaint);
                saveHighScore();
                getHolder().unlockCanvasAndPost(canvas);
                sleepAndExit();
                return;
            }

            getHolder().unlockCanvasAndPost(canvas);
        }
    }

    // TODO: Should a timer be used instead of a thread?
    private void sleep() {
        try {
            Thread.sleep(17);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    public void resume() {
        thread = new Thread(this);
        isRunning = true;
        thread.start();
    }

    public void pause() {
        try {
            isRunning = false;
            thread.join();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    private void sleepAndExit() {
        try {
            Thread.sleep(3000);
            gameActivity.startActivity(new Intent(gameActivity, MainActivity.class));
            gameActivity.finish();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    // TODO: Extract repeated touch boundary checks into a method
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN: {
                int arrowLongSide = arrows.left.arrowBitmap.getWidth();
                int arrowShortSide = arrows.left.arrowBitmap.getHeight();
                touchX = event.getX();
                touchY = event.getY();
                initialTouchX = touchX;
                initialTouchY = touchY;
                initialArrowSideLength = arrows.sideLength;
                if ((event.getX() >= arrows.left.x) &&
                        (event.getX() <= arrows.left.x + arrowLongSide)
                        && (event.getY() >= arrows.left.y) &&
                        (event.getY() <= arrows.left.y + arrowShortSide))
                {
                    cat.motion = motionEnum.LEFT;
                    arrows.left.isPressed = true;
                } else if ((event.getX() >= arrows.right.x) &&
                        (event.getX() <= arrows.right.x + arrowLongSide)
                        && (event.getY() >= arrows.right.y) &&
                        (event.getY() <= arrows.right.y + arrowShortSide))
                {
                    cat.motion = motionEnum.RIGHT;
                    arrows.right.isPressed = true;
                } else if ((event.getX() >= arrows.up.x) &&
                        (event.getX() <= arrows.up.x + arrowShortSide)
                        && (event.getY() >= arrows.up.y) &&
                        (event.getY() <= arrows.up.y + arrowLongSide))
                {
                    cat.motion = motionEnum.UP;
                    arrows.up.isPressed = true;
                } else if ((event.getX() >= arrows.down.x) &&
                        (event.getX() <= arrows.down.x + arrowShortSide)
                        && (event.getY() >= arrows.down.y) &&
                        (event.getY() <= arrows.down.y + arrowLongSide))
                {
                    cat.motion = motionEnum.DOWN;
                    arrows.down.isPressed = true;
                }
                if ((touchX >= arrows.largeSquare.x) &&
                        (touchX <= (arrows.largeSquare.x + arrows.largeSquare.sideLength))
                        && (touchY >= arrows.largeSquare.y) &&
                        (touchY <= (arrows.largeSquare.y + arrows.largeSquare.sideLength))
                        && !isResizing) {
                    arrows.largeSquare.isPressed = true;
                }
                if ((touchX >= arrows.littleSquare.x) && (touchX <= (arrows.littleSquare.x +
                        arrows.littleSquare.sideLength)) && (touchY >= arrows.littleSquare.y) &&
                        (touchY <= (arrows.littleSquare.y + arrows.littleSquare.sideLength))) {
                    arrows.littleSquare.isPressed = true;
                }
                break;
            }
            case MotionEvent.ACTION_UP: {
                cat.motion = motionEnum.IDLE;
                isMoving = false;
                isResizing = false;
                arrows.up.isPressed = false;
                arrows.left.isPressed = false;
                arrows.right.isPressed = false;
                arrows.down.isPressed = false;
                arrows.largeSquare.isPressed = false;
                arrows.littleSquare.isPressed = false;
                break;
            }
            case MotionEvent.ACTION_MOVE: {
                int arrowLongSide = arrows.left.arrowBitmap.getWidth();
                int arrowShortSide = arrows.left.arrowBitmap.getHeight();

                // Resize the control arrows
                if (((touchX >= arrows.littleSquare.x) && (touchX <= (arrows.littleSquare.x +
                        arrows.littleSquare.sideLength)) && (touchY >= arrows.littleSquare.y) &&
                        (touchY <= (arrows.littleSquare.y + arrows.littleSquare.sideLength)))
                        || (isResizing)) {
                    int newSideLength = 0;

                    arrows.littleSquare.isPressed = true;
                    isResizing = true;

                    dragDx = event.getX() - initialTouchX;
                    dragDy = initialTouchY - event.getY();

                    if (Math.abs(dragDx) < Math.abs(dragDy)) {
                        newSideLength = initialArrowSideLength + (int) dragDx;
                    } else {
                        newSideLength = initialArrowSideLength + (int) dragDy;
                    }
                    arrows.setSize(getResources(), newSideLength);
                    arrowLongSide = arrows.left.arrowBitmap.getWidth();
                    arrowShortSide = arrows.left.arrowBitmap.getHeight();
                }

                // Move the control arrows
                if (((touchX >= arrows.largeSquare.x)
                        && (touchX <= (arrows.largeSquare.x + arrows.largeSquare.sideLength))
                        && (touchY >= arrows.largeSquare.y)
                        && (touchY <= (arrows.largeSquare.y + arrows.largeSquare.sideLength))
                        && !isResizing) || isMoving) {
                    int updatedX;
                    int updatedY;

                    arrows.largeSquare.isPressed = true;
                    isMoving = true;

                    dragDx = event.getX() - touchX;
                    dragDy = event.getY() - touchY;

                    updatedX = (int) (arrows.x + dragDx);
                    updatedY = (int) (arrows.y + dragDy);

                    // Arrows must stay within limits
                    if (updatedX < margin) {
                        updatedX = margin;
                    }
                    if (updatedX > screenX - margin - arrows.sideLength) {
                        updatedX = screenX - margin - arrows.sideLength;
                    }
                    if (updatedY < margin) {
                        updatedY = margin;
                    }
                    if (updatedY > screenY - margin - arrows.sideLength) {
                        updatedY = screenY - margin - arrows.sideLength;
                    }

                    arrows.updatePosition(updatedX, updatedY);

                    // TODO: Check whether updating touchX and touchY is necessary
                    touchX = event.getX();
                    touchY = event.getY();
                } else if (cat.motion == motionEnum.LEFT) {
                    if (!((event.getX() >= arrows.left.x) &&
                            (event.getX() <= arrows.left.x + arrowLongSide)
                            && (event.getY() >= arrows.left.y) &&
                            (event.getY() <= arrows.left.y + arrowShortSide))) {
                        cat.motion = motionEnum.IDLE;
                    }
                } else if (cat.motion == motionEnum.RIGHT) {
                    if (!((event.getX() >= arrows.right.x) &&
                            (event.getX() <= arrows.right.x + arrowLongSide)
                            && (event.getY() >= arrows.right.y) &&
                            (event.getY() <= arrows.right.y + arrowShortSide))) {
                        cat.motion = motionEnum.IDLE;
                    }
                } else if (cat.motion == motionEnum.UP) {
                    if (!((event.getX() >= arrows.up.x) &&
                            (event.getX() <= arrows.up.x + arrowShortSide)
                            && (event.getY() >= arrows.up.y) &&
                            (event.getY() <= arrows.up.y + arrowLongSide))) {
                        cat.motion = motionEnum.IDLE;
                    }
                } else if (cat.motion == motionEnum.DOWN) {
                    if (!((event.getX() >= arrows.down.x) &&
                            (event.getX() <= arrows.down.x + arrowShortSide)
                            && (event.getY() >= arrows.down.y) &&
                            (event.getY() <= arrows.down.y + arrowLongSide))) {
                        cat.motion = motionEnum.IDLE;
                    }
                }
                break;
            }
            default: {
                break;
            }
        }
        return true;
    }

    // TODO: Repeatedly add (2 * Math.PI) while the angle is negative, not just once
    static double positiveAndLessThan2Pi(double angle) {
        return (angle + (2 * Math.PI)) % (2 * Math.PI);
    }

    static double calcRayLength(double alphaRad, double xP, double yP, double screenXDouble,
                                double screenYDouble) {
        double dist1;
        double dist2;
        double x;
        double y;
        double m;

        if (alphaRad == 0) {
            dist1 = dist(xP, yP, screenXDouble, yP);
            dist2 = dist1;
        } else if (alphaRad < (Math.PI / 2)) {
            m = Math.tan(alphaRad);

            // Point 1: x = screenXDouble
            y = (m * (screenXDouble - xP)) + yP;
            dist1 = dist(xP, yP, screenXDouble, y);

            // Point 2: y = screenYDouble
            x = (screenYDouble + (m * xP) - yP) / m;
            dist2 = dist(xP, yP, x, screenYDouble);
        } else if (alphaRad == (Math.PI / 2)) {
            dist1 = dist(xP, yP, xP, screenYDouble);
            dist2 = dist1;
        } else if (alphaRad < Math.PI) {
            m = Math.tan(alphaRad);

            // Point 1: y = screenYDouble
            x = (screenYDouble + (m * xP) - yP) / m;
            dist1 = dist(xP, yP, x, screenYDouble);

            // Point 2: x = 0
            y = (-m * xP) + yP;
            dist2 = dist(xP, yP, 0, y);
        } else if (alphaRad == Math.PI) {
            dist1 = dist(xP, yP, 0, yP);
            dist2 = dist1;
        } else if (alphaRad < (Math.PI * 3 / 2)) {
            m = Math.tan(alphaRad);

            // Point 1: x = 0
            y = (-m * xP) + yP;
            dist1 = dist(xP, yP, 0, y);

            // Point 2: y = 0
            x = ((m * xP) - yP) / m;
            dist2 = dist(xP, yP, x, 0);
        } else if (alphaRad == (Math.PI * 3 / 2)) {
            dist1 = dist(xP, yP, xP, 0);
            dist2 = dist1;
        } else {
            m = Math.tan(alphaRad);

            // Point 1: y = 0
            x = ((m * xP) - yP) / m;
            dist1 = dist(xP, yP, x, 0);

            // Point 2: x = screenXDouble
            y = (m * (screenXDouble - xP)) + yP;
            dist2 = dist(xP, yP, screenXDouble, y);
        }

        return Math.min(dist1, dist2);
    }

    // Calculate the Euclidean distance between two points
    static double dist(double x1, double y1, double x2, double y2) {
        double deltaX = x2 - x1;
        double deltaY = y2 - y1;
        return Math.sqrt(Math.pow(deltaX, 2) + Math.pow(deltaY, 2));
    }

    static motionEnum angleToMotionEnum(double angle) {
        angle = positiveAndLessThan2Pi(angle);

        if ((angle >= (7f / 4f * Math.PI)) || (angle <= (1f / 4f * Math.PI))) {
            return motionEnum.RIGHT;
        } else if ((angle > (1f / 4f * Math.PI)) && (angle < (3f / 4f * Math.PI))) {
            return motionEnum.DOWN;
        } else if ((angle >= (3f / 4f * Math.PI)) && (angle <= (5f / 4f * Math.PI))) {
            return motionEnum.LEFT;
        } else if ((angle > (5f / 4f * Math.PI)) && (angle < (7f / 4f * Math.PI))) {
            return motionEnum.UP;
        } else {
            return motionEnum.IDLE;
        }
    }

    static double offsetMultiplierToOffset(int offsetMultiplier) {
        return offsetMultiplier * Math.PI / 4;
    }

    private void saveHighScore() {
        if (score > prefs.getInt("highscore", 0)) {
            SharedPreferences.Editor editor = prefs.edit();
            editor.putInt("highscore", score);
            editor.apply();
        }
    }

    // TODO: Add button to reset high score
    private void resetHighScore() {
        SharedPreferences.Editor editor = prefs.edit();
        editor.remove("highscore").apply();
    }
}
