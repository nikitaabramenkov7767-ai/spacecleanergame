package com.mygdx.game.objects;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.World;
import com.mygdx.game.GameSettings;

public class TrashObject extends GameObject {

    public enum TrashType { GOLD, DIAMOND, BIO }

    private int livesLeft;
    private TrashType type;

    public TrashObject(TrashType type, String texturePath, int width, int height, World world, float difficultyMultiplier) {
        super(
            texturePath,
            width / 2 + 30 + MathUtils.random(GameSettings.SCREEN_WIDTH - 60 - width),
            GameSettings.SCREEN_HEIGHT + height / 2,
            width, height,
            world,
            GameSettings.TRASH_BIT
        );

        this.type = type;

        float baseSpeed;

        if (type == TrashType.BIO) {
            this.livesLeft = 3;
            baseSpeed = -4f;
        } else if (type == TrashType.DIAMOND) {
            this.livesLeft = 1;
            baseSpeed = -9f;
        } else {
            this.livesLeft = 1;
            baseSpeed = -6f;
        }

        body.setLinearVelocity(new Vector2(0, baseSpeed * difficultyMultiplier));
    }

    public boolean isInFrame() {
        return getY() + height / 2 > 0;
    }

    public boolean isAlive() {
        return livesLeft > 0;
    }

    @Override
    public void hit() {
        livesLeft--;
    }
}
