package com.mygdx.game;

import com.badlogic.gdx.utils.TimeUtils;
import com.mygdx.game.managers.MemoryManager;

public class GameSession {

    public GameState state;
    long nextTrashSpawnTime;
    long sessionStartTime;
    long pauseStartTime;
    private int score;
    int destructedTrashNumber;

    public GameSession() {
    }

    public void startGame() {
        state = GameState.PLAYING;
        score = 0;
        destructedTrashNumber = 0;
        sessionStartTime = TimeUtils.millis();
        nextTrashSpawnTime = sessionStartTime + 500;
    }

    public void pauseGame() {
        state = GameState.PAUSED;
        pauseStartTime = TimeUtils.millis();
    }

    public void resumeGame() {
        state = GameState.PLAYING;
        sessionStartTime += TimeUtils.millis() - pauseStartTime;
    }

    public void endGame() {
        updateScore();
        state = GameState.ENDED;
        MemoryManager.saveTableRecords(getScore());
    }

    public void destructionRegistration() {
        destructedTrashNumber += 1;
    }

    public void updateScore() {
        score = (int) (TimeUtils.millis() - sessionStartTime) / 100 + destructedTrashNumber * 100;
    }

    public int getScore() {
        return score;
    }

    public float getDifficultyMultiplier() {
        long secondsPlayed = (TimeUtils.millis() - sessionStartTime) / 1000;
        float multiplier = 1.0f + (secondsPlayed / 10f) * 0.1f;
        return Math.min(multiplier, 3.0f);
    }

    public boolean shouldSpawnTrash() {
        if (nextTrashSpawnTime <= TimeUtils.millis()) {
            float diff = getDifficultyMultiplier();
            long cooldown = (long) (GameSettings.STARTING_TRASH_APPEARANCE_COOL_DOWN / diff);
            nextTrashSpawnTime = TimeUtils.millis() + Math.max(cooldown, 300);
            return true;
        }
        return false;
    }
}
