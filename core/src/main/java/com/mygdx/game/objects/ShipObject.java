package com.mygdx.game.objects;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.World;
import com.mygdx.game.GameSettings;

public class ShipObject extends GameObject {

    private int livesLeft = 3;
    private float shieldTimer = 0;
    private float tripleShotTimer = 0;

    private float shootCooldown = 0.6f;
    private float shootTimer = 0;

    public ShipObject(String texturePath, int x, int y, int width, int height, World world) {
        super(texturePath, x, y, width, height, world, GameSettings.SHIP_BIT);
        body.setLinearDamping(15f);
    }

    public void update(float delta) {
        if (shieldTimer > 0) shieldTimer -= delta;
        if (tripleShotTimer > 0) tripleShotTimer -= delta;
        if (shootTimer > 0) shootTimer -= delta;
    }

    public void activateShield(float duration) { this.shieldTimer = duration; }
    public void activateTripleShot(float duration) { this.tripleShotTimer = duration; }
    public boolean isShieldActive() { return shieldTimer > 0; }
    public boolean isTripleShotActive() { return tripleShotTimer > 0; }

    public void move(float tx, float ty) {
        float dx = tx - getX();
        float dy = ty - getY();

        if (Math.abs(dx) < 8 && Math.abs(dy) < 8) {
            stop();
            return;
        }

        Vector2 velocity = new Vector2(dx * 12f, dy * 12f);
        float maxVelocity = 60f;
        if (velocity.len() > maxVelocity) velocity.setLength(maxVelocity);

        body.setLinearVelocity(velocity);
    }

    public void stop() { body.setLinearVelocity(0, 0); }

    public boolean needToShoot() {
        if (shootTimer <= 0 && isAlive()) {
            shootTimer = shootCooldown;
            return true;
        }
        return false;
    }

    @Override
    public void hit() {
        if (isShieldActive()) return;
        livesLeft--;
    }

    public int getLivesLeft() { return livesLeft; }
    public boolean isAlive() { return livesLeft > 0; }

    @Override
    public void draw(SpriteBatch batch) {
        if (isShieldActive()) batch.setColor(0.4f, 0.7f, 1f, 1f);
        super.draw(batch);
        batch.setColor(1, 1, 1, 1);
    }
}
