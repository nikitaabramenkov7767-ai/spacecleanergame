package com.mygdx.game.managers;

import com.badlogic.gdx.physics.box2d.Contact;
import com.badlogic.gdx.physics.box2d.ContactImpulse;
import com.badlogic.gdx.physics.box2d.ContactListener;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.Manifold;
import com.badlogic.gdx.physics.box2d.World;
import com.mygdx.game.GameSettings;
import com.mygdx.game.objects.GameObject;
import com.mygdx.game.objects.PowerUpObject;
import com.mygdx.game.screens.GameScreen;

public class ContactManager {

    public ContactManager(World world, final GameScreen gameScreen) {
        world.setContactListener(new ContactListener() {
            @Override
            public void beginContact(Contact contact) {
                Fixture fixA = contact.getFixtureA();
                Fixture fixB = contact.getFixtureB();

                if (fixA.getUserData() == null || fixB.getUserData() == null) return;

                int cDef = fixA.getFilterData().categoryBits;
                int cDef2 = fixB.getFilterData().categoryBits;

                if ((cDef == GameSettings.SHIP_BIT && cDef2 == GameSettings.TRASH_BIT) ||
                    (cDef2 == GameSettings.SHIP_BIT && cDef == GameSettings.TRASH_BIT)) {

                    Fixture objectFixture = (cDef == GameSettings.SHIP_BIT) ? fixB : fixA;
                    GameObject object = (GameObject) objectFixture.getUserData();
                    GameObject ship = (GameObject) ((cDef == GameSettings.SHIP_BIT) ? fixA : fixB).getUserData();

                    if (object instanceof PowerUpObject) {
                        gameScreen.activatePowerUp(((PowerUpObject) object).type);
                        object.hit();
                    } else {
                        ship.hit();
                        object.hit();
                        gameScreen.shake();
                    }
                }

                if ((cDef == GameSettings.TRASH_BIT && cDef2 == GameSettings.BULLET_BIT) ||
                    (cDef2 == GameSettings.TRASH_BIT && cDef == GameSettings.BULLET_BIT)) {

                    Fixture trashFixture = (cDef == GameSettings.TRASH_BIT) ? fixA : fixB;

                    if (!(trashFixture.getUserData() instanceof PowerUpObject)) {
                        ((GameObject) fixA.getUserData()).hit();
                        ((GameObject) fixB.getUserData()).hit();
                    }
                }
            }

            @Override public void endContact(Contact contact) {}
            @Override public void preSolve(Contact contact, Manifold oldManifold) {}
            @Override public void postSolve(Contact contact, ContactImpulse impulse) {}
        });
    }
}
