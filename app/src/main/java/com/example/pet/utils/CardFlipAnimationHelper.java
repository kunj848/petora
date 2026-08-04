package com.example.pet.utils;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;

/**
 * CardFlipAnimationHelper - Handles smooth card flip animations
 * Provides flip front-to-back and back-to-front animations
 */
public class CardFlipAnimationHelper {

    private static final int FLIP_DURATION = 400; // milliseconds
    private static final float HALF_FLIP = 90f;

    /**
     * Performs a smooth flip animation from front to back
     * 
     * @param frontView - The front side view
     * @param backView - The back side view
     * @param onFlipComplete - Callback when flip is complete
     */
    public static void flipToBack(View frontView, View backView, Runnable onFlipComplete) {
        if (frontView == null || backView == null) {
            if (onFlipComplete != null) onFlipComplete.run();
            return;
        }

        // Create animator for front view (rotate to 90 degrees, then hide)
        ObjectAnimator frontFlip = ObjectAnimator.ofFloat(frontView, "rotationY", 0f, HALF_FLIP);
        frontFlip.setDuration(FLIP_DURATION / 2);
        frontFlip.setInterpolator(new AccelerateDecelerateInterpolator());
        frontFlip.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(android.animation.Animator animation) {
                frontView.setVisibility(View.GONE);
                backView.setVisibility(View.VISIBLE);
                backView.setRotationY(HALF_FLIP);
            }
        });

        // Create animator for back view (rotate from -90 to 0 degrees)
        ObjectAnimator backFlip = ObjectAnimator.ofFloat(backView, "rotationY", -HALF_FLIP, 0f);
        backFlip.setDuration(FLIP_DURATION / 2);
        backFlip.setInterpolator(new AccelerateDecelerateInterpolator());

        // Combine animations
        AnimatorSet flipSet = new AnimatorSet();
        flipSet.playSequentially(frontFlip, backFlip);
        flipSet.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(android.animation.Animator animation) {
                if (onFlipComplete != null) {
                    onFlipComplete.run();
                }
            }
        });
        flipSet.start();
    }

    /**
     * Performs a smooth flip animation from back to front
     * 
     * @param backView - The back side view
     * @param frontView - The front side view
     * @param onFlipComplete - Callback when flip is complete
     */
    public static void flipToFront(View backView, View frontView, Runnable onFlipComplete) {
        if (backView == null || frontView == null) {
            if (onFlipComplete != null) onFlipComplete.run();
            return;
        }

        // Create animator for back view (rotate to -90 degrees, then hide)
        ObjectAnimator backFlip = ObjectAnimator.ofFloat(backView, "rotationY", 0f, -HALF_FLIP);
        backFlip.setDuration(FLIP_DURATION / 2);
        backFlip.setInterpolator(new AccelerateDecelerateInterpolator());
        backFlip.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(android.animation.Animator animation) {
                backView.setVisibility(View.GONE);
                frontView.setVisibility(View.VISIBLE);
                frontView.setRotationY(-HALF_FLIP);
            }
        });

        // Create animator for front view (rotate from 90 to 0 degrees)
        ObjectAnimator frontFlip = ObjectAnimator.ofFloat(frontView, "rotationY", HALF_FLIP, 0f);
        frontFlip.setDuration(FLIP_DURATION / 2);
        frontFlip.setInterpolator(new AccelerateDecelerateInterpolator());

        // Combine animations
        AnimatorSet flipSet = new AnimatorSet();
        flipSet.playSequentially(backFlip, frontFlip);
        flipSet.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(android.animation.Animator animation) {
                if (onFlipComplete != null) {
                    onFlipComplete.run();
                }
            }
        });
        flipSet.start();
    }

    /**
     * Resets card state to front view (no animation)
     * Used for view recycling to prevent state carryover
     * 
     * @param frontView - The front side view
     * @param backView - The back side view
     */
    public static void resetCardState(View frontView, View backView) {
        if (frontView != null) {
            frontView.setVisibility(View.VISIBLE);
            frontView.setRotationY(0f);
        }
        if (backView != null) {
            backView.setVisibility(View.GONE);
            backView.setRotationY(0f);
        }
    }
}

