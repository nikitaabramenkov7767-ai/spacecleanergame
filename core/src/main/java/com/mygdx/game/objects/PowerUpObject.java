package com.mygdx.game.objects;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.World;
import com.mygdx.game.GameSettings;

public class PowerUpObject extends GameObject {

    public enum Type { SHIELD, TRIPLE, SLOWMO }
    public Type type;
    public boolean isHit = false;

    public PowerUpObject(Type type, String texturePath, float x, float y, World world) {
        super(
            texturePath,
            (int) x,
            (int) y,
            70, 70,
            world,
            GameSettings.TRASH_BIT
        );
        this.type = type;
        body.setLinearVelocity(new Vector2(0, -3f));
    }

    public boolean isInFrame() {
        return getY() + height / 2 > 0;
    }

    @Override
    public void hit() {
        isHit = true;
    }
}
