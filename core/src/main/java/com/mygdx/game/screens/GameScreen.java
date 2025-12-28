package com.mygdx.game.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.ScreenUtils;
import com.mygdx.game.managers.ContactManager;
import com.mygdx.game.GameResources;
import com.mygdx.game.GameSession;
import com.mygdx.game.GameSettings;
import com.mygdx.game.GameState;
import com.mygdx.game.MyGdxGame;
import com.mygdx.game.managers.MemoryManager;
import com.mygdx.game.objects.*;
import com.mygdx.game.ui.*;
import java.util.ArrayList;

public class GameScreen extends ScreenAdapter {
    MyGdxGame myGdxGame;
    GameSession gameSession;
    ShipObject shipObject;
    ArrayList<TrashObject> trashArray;
    ArrayList<BulletObject> bulletArray;
    ArrayList<PowerUpObject> powerUpArray;
    ContactManager contactManager;

    MovingBackgroundView backgroundView;
    LiveView liveView;
    TextView scoreTextView;
    ButtonView pauseButton;
    ImageView fullBlackoutView;
    TextView pauseTextView;
    ButtonView homeButton, continueButton, homeButtonEnd;
    RecordsListView recordsListView;
    TextView recordsTextView;

    private float shakeTimer = 0;

    public GameScreen(MyGdxGame myGdxGame) {
        this.myGdxGame = myGdxGame;
        gameSession = new GameSession();
        contactManager = new ContactManager(myGdxGame.world, this);
        trashArray = new ArrayList<>();
        bulletArray = new ArrayList<>();
        powerUpArray = new ArrayList<>();

        shipObject = new ShipObject(GameResources.SHIP_IMG_PATH, GameSettings.SCREEN_WIDTH / 2, 150, GameSettings.SHIP_WIDTH, GameSettings.SHIP_HEIGHT, myGdxGame.world);
        backgroundView = new MovingBackgroundView(GameResources.BACKGROUND_IMG_PATH);
        liveView = new LiveView(305, 1215);
        scoreTextView = new TextView(myGdxGame.commonWhiteFont, 50, 1215);
        pauseButton = new ButtonView(605, 1200, 46, 54, GameResources.PAUSE_IMG_PATH);

        fullBlackoutView = new ImageView(0, 0, GameResources.BLACKOUT_FULL_IMG_PATH);
        pauseTextView = new TextView(myGdxGame.largeWhiteFont, 282, 842, "Pause");
        homeButton = new ButtonView(138, 695, 200, 70, myGdxGame.commonBlackFont, GameResources.BUTTON_SHORT_BG_IMG_PATH, "Home");
        continueButton = new ButtonView(393, 695, 200, 70, myGdxGame.commonBlackFont, GameResources.BUTTON_SHORT_BG_IMG_PATH, "Continue");

        recordsTextView = new TextView(myGdxGame.largeWhiteFont, 206, 842, "Last records");
        recordsListView = new RecordsListView(myGdxGame.commonWhiteFont, 690);
        homeButtonEnd = new ButtonView(280, 365, 160, 70, myGdxGame.commonBlackFont, GameResources.BUTTON_SHORT_BG_IMG_PATH, "Home");
    }

    public void shake() {
        shakeTimer = 0.3f;
    }

    public void activatePowerUp(PowerUpObject.Type type) {
        switch (type) {
            case SHIELD: shipObject.activateShield(10f); break;
            case TRIPLE: shipObject.activateTripleShot(7f); break;
            case SLOWMO:
                for (TrashObject t : trashArray) t.body.setLinearVelocity(t.body.getLinearVelocity().scl(0.5f));
                break;
        }
    }

    @Override
    public void render(float delta) {
        handleInput();

        if (gameSession.state == GameState.PLAYING) {
            shipObject.update(delta);

            if (gameSession.shouldSpawnTrash()) {
                spawnTrash();
            }

            if (shipObject.needToShoot()) createBullets();

            if (!shipObject.isAlive()) {
                gameSession.endGame();
                recordsListView.setRecords(MemoryManager.loadRecordsTable());
            }

            updateObjects();
            backgroundView.move();
            gameSession.updateScore();
            myGdxGame.stepWorld();
        }
        draw(delta);
    }

    private void createBullets() {
        float x = shipObject.getX();
        float y = shipObject.getY() + shipObject.height / 2;

        if (shipObject.isTripleShotActive()) {
            bulletArray.add(new BulletObject(GameResources.BULLET_IMG_PATH, (int)x, (int)y, GameSettings.BULLET_WIDTH, GameSettings.BULLET_HEIGHT, myGdxGame.world));
            bulletArray.add(new BulletObject(GameResources.BULLET_IMG_PATH, (int)x - 45, (int)y - 20, GameSettings.BULLET_WIDTH, GameSettings.BULLET_HEIGHT, myGdxGame.world));
            bulletArray.add(new BulletObject(GameResources.BULLET_IMG_PATH, (int)x + 45, (int)y - 20, GameSettings.BULLET_WIDTH, GameSettings.BULLET_HEIGHT, myGdxGame.world));
        } else {
            bulletArray.add(new BulletObject(GameResources.BULLET_IMG_PATH, (int)x, (int)y, GameSettings.BULLET_WIDTH, GameSettings.BULLET_HEIGHT, myGdxGame.world));
        }

        if (myGdxGame.audioManager.isSoundOn) myGdxGame.audioManager.shootSound.play(0.4f);
    }

    private void handleInput() {
        if (Gdx.input.isTouched()) {
            myGdxGame.touch = myGdxGame.camera.unproject(new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0));

            if (gameSession.state == GameState.PLAYING) {
                if (pauseButton.isHit(myGdxGame.touch.x, myGdxGame.touch.y)) {
                    gameSession.pauseGame();
                    shipObject.stop();
                } else {
                    shipObject.move(myGdxGame.touch.x, myGdxGame.touch.y);
                }
            } else if (gameSession.state == GameState.PAUSED) {
                if (continueButton.isHit(myGdxGame.touch.x, myGdxGame.touch.y)) gameSession.resumeGame();
                if (homeButton.isHit(myGdxGame.touch.x, myGdxGame.touch.y)) myGdxGame.setScreen(myGdxGame.menuScreen);
            } else if (gameSession.state == GameState.ENDED) {
                if (homeButtonEnd.isHit(myGdxGame.touch.x, myGdxGame.touch.y)) myGdxGame.setScreen(myGdxGame.menuScreen);
            }
        } else if (gameSession.state == GameState.PLAYING) {
            shipObject.stop();
        }
    }

    private void spawnPowerUpAt(float x, float y) {
        int pType = MathUtils.random(0, 2);
        PowerUpObject.Type type = PowerUpObject.Type.values()[pType];
        String path = (pType == 0) ? GameResources.POWERUP_SHIELD_IMG_PATH :
            (pType == 1) ? GameResources.POWERUP_TRIPLE_IMG_PATH : GameResources.POWERUP_SLOWMO_IMG_PATH;

        powerUpArray.add(new PowerUpObject(type, path, x, y, myGdxGame.world));
    }

    private void spawnTrash() {
        int random = MathUtils.random(0, 2);
        TrashObject.TrashType type = (random == 0) ? TrashObject.TrashType.BIO : (random == 1) ? TrashObject.TrashType.DIAMOND : TrashObject.TrashType.GOLD;
        String path = (random == 0) ? GameResources.TRASH_BIO_IMG_PATH : (random == 1) ? GameResources.TRASH_DIAMOND_IMG_PATH : GameResources.TRASH_GOLD_IMG_PATH;
        trashArray.add(new TrashObject(type, path, GameSettings.TRASH_WIDTH, GameSettings.TRASH_HEIGHT, myGdxGame.world, gameSession.getDifficultyMultiplier()));
    }

    private void updateObjects() {
        for (int i = 0; i < trashArray.size(); i++) {
            TrashObject t = trashArray.get(i);
            if (!t.isAlive() || !t.isInFrame()) {
                if (!t.isAlive()) {
                    gameSession.destructionRegistration();
                    if (MathUtils.random(1, 100) <= 15) {
                        spawnPowerUpAt(t.getX(), t.getY());
                    }
                    if (myGdxGame.audioManager.isSoundOn) myGdxGame.audioManager.explosionSound.play(0.2f);
                }
                myGdxGame.world.destroyBody(t.body);
                trashArray.remove(i--);
            }
        }
        for (int i = 0; i < powerUpArray.size(); i++) {
            if (powerUpArray.get(i).isHit || !powerUpArray.get(i).isInFrame()) {
                myGdxGame.world.destroyBody(powerUpArray.get(i).body);
                powerUpArray.remove(i--);
            }
        }
        for (int i = 0; i < bulletArray.size(); i++) {
            if (bulletArray.get(i).hasToBeDestroyed()) {
                myGdxGame.world.destroyBody(bulletArray.get(i).body);
                bulletArray.remove(i--);
            }
        }
    }

    private void draw(float delta) {
        if (shakeTimer > 0) {
            shakeTimer -= delta;
            float p = 15f * shakeTimer;
            myGdxGame.camera.position.set(GameSettings.SCREEN_WIDTH/2f + MathUtils.random(-p, p), GameSettings.SCREEN_HEIGHT/2f + MathUtils.random(-p, p), 0);
        } else {
            myGdxGame.camera.position.set(GameSettings.SCREEN_WIDTH/2f, GameSettings.SCREEN_HEIGHT/2f, 0);
        }

        myGdxGame.camera.update();
        myGdxGame.batch.setProjectionMatrix(myGdxGame.camera.combined);

        ScreenUtils.clear(Color.CLEAR);
        myGdxGame.batch.begin();
        backgroundView.draw(myGdxGame.batch);
        for (TrashObject t : trashArray) t.draw(myGdxGame.batch);
        for (PowerUpObject p : powerUpArray) p.draw(myGdxGame.batch);
        for (BulletObject b : bulletArray) b.draw(myGdxGame.batch);
        shipObject.draw(myGdxGame.batch);

        scoreTextView.setText("Score: " + gameSession.getScore());
        scoreTextView.draw(myGdxGame.batch);
        liveView.setLeftLives(shipObject.getLivesLeft());
        liveView.draw(myGdxGame.batch);
        pauseButton.draw(myGdxGame.batch);

        if (gameSession.state == GameState.PAUSED) {
            fullBlackoutView.draw(myGdxGame.batch);
            pauseTextView.draw(myGdxGame.batch);
            homeButton.draw(myGdxGame.batch);
            continueButton.draw(myGdxGame.batch);
        }
        if (gameSession.state == GameState.ENDED) {
            fullBlackoutView.draw(myGdxGame.batch);
            recordsTextView.draw(myGdxGame.batch);
            recordsListView.draw(myGdxGame.batch);
            homeButtonEnd.draw(myGdxGame.batch);
        }
        myGdxGame.batch.end();
    }

    @Override public void show() { restartGame(); }

    private void restartGame() {
        for (TrashObject t : trashArray) myGdxGame.world.destroyBody(t.body);
        trashArray.clear();
        for (PowerUpObject p : powerUpArray) myGdxGame.world.destroyBody(p.body);
        powerUpArray.clear();
        for (BulletObject b : bulletArray) myGdxGame.world.destroyBody(b.body);
        bulletArray.clear();
        if (shipObject != null && shipObject.body != null) myGdxGame.world.destroyBody(shipObject.body);
        shipObject = new ShipObject(GameResources.SHIP_IMG_PATH, GameSettings.SCREEN_WIDTH/2, 150, GameSettings.SHIP_WIDTH, GameSettings.SHIP_HEIGHT, myGdxGame.world);
        gameSession.startGame();
    }
}
