package com.example.ninja;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

/** Landscape platformer prototype with four themed zones and touch controls. */
public class NinjaGame extends ApplicationAdapter {
    private static final float W = 960f, H = 540f;
    private OrthographicCamera camera;
    private Viewport viewport;
    private final Matrix4 uiProjection = new Matrix4().setToOrtho2D(0, 0, W, H);
    private ShapeRenderer shapes;
    private SpriteBatch batch;
    private BitmapFont font;

    private float x = 150f, y = 90f, vy, nextCoinAt = 650f;
    private int health = 5, coins, zone;
    private float actionTimer;
    private boolean grounded = true;
    private boolean wasJumpTouched, wasActionTouched;

    private final Rectangle left = new Rectangle(24, 22, 100, 86);
    private final Rectangle right = new Rectangle(140, 22, 100, 86);
    private final Rectangle jump = new Rectangle(790, 22, 72, 86);
    private final Rectangle action = new Rectangle(870, 22, 72, 86);

    @Override public void create() {
        camera = new OrthographicCamera();
        viewport = new FitViewport(W, H, camera);
        shapes = new ShapeRenderer();
        batch = new SpriteBatch();
        font = new BitmapFont();
        font.getData().setScale(1.25f);
    }

    @Override public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override public void render() {
        float dt = Math.min(Gdx.graphics.getDeltaTime(), 0.04f);
        update(dt);
        Gdx.gl.glClearColor(0.035f, 0.055f, 0.065f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        camera.position.set(x + W * 0.36f, H * 0.5f, 0f);
        camera.update();
        drawWorld();
        drawUi();
    }

    private boolean pressed(Rectangle area) {
        for (int i = 0; i < 5; i++) {
            if (!Gdx.input.isTouched(i)) continue;
            float sx = Gdx.input.getX(i) * W / Math.max(1, Gdx.graphics.getWidth());
            float sy = H - Gdx.input.getY(i) * H / Math.max(1, Gdx.graphics.getHeight());
            if (area.contains(sx, sy)) return true;
        }
        return false;
    }

    private void update(float dt) {
        boolean moveLeft = Gdx.input.isKeyPressed(Input.Keys.LEFT)
                || Gdx.input.isKeyPressed(Input.Keys.A) || pressed(left);
        boolean moveRight = Gdx.input.isKeyPressed(Input.Keys.RIGHT)
                || Gdx.input.isKeyPressed(Input.Keys.D) || pressed(right);
        if (moveLeft != moveRight) x += (moveRight ? 1f : -1f) * 260f * dt;

        boolean jumpTouched = pressed(jump);
        boolean actionTouched = pressed(action);
        boolean jumpPressed = Gdx.input.isKeyJustPressed(Input.Keys.SPACE)
                || Gdx.input.isKeyJustPressed(Input.Keys.UP)
                || (jumpTouched && !wasJumpTouched);
        boolean actionPressed = Gdx.input.isKeyJustPressed(Input.Keys.J)
                || (actionTouched && !wasActionTouched);
        wasJumpTouched = jumpTouched;
        wasActionTouched = actionTouched;
        if (jumpPressed && grounded) {
            vy = 610f;
            grounded = false;
        }
        if (actionPressed) actionTimer = 0.22f;

        actionTimer = Math.max(0f, actionTimer - dt);
        float previousY = y;
        vy -= 1500f * dt;
        y += vy * dt;
        grounded = false;
        float platformOrigin = (float) Math.floor((x - 250f) / 1040f) * 1040f;
        if (vy <= 0f) {
            for (int i = 0; i < 8; i++) {
                float platformX = platformOrigin + i * 260f;
                float platformY = 176f + (i % 2) * 32f;
                boolean horizontalOverlap = x + 34f > platformX && x < platformX + 145f;
                if (horizontalOverlap && previousY >= platformY && y <= platformY) {
                    y = platformY;
                    vy = 0f;
                    grounded = true;
                    break;
                }
            }
        }
        if (!grounded && y <= 90f) {
            y = 90f;
            vy = 0f;
            grounded = true;
        }

        x = Math.max(0f, x);
        while (zone < 3 && x > 650f + zone * 1800f) zone++;
        if (x > nextCoinAt) {
            coins++;
            nextCoinAt += 430f;
        }
    }

    private void drawWorld() {
        shapes.setProjectionMatrix(camera.combined);
        shapes.begin(ShapeRenderer.ShapeType.Filled);

        // A distinct colour palette for each region; these are temporary scene placeholders.
        if (zone == 0) shapes.setColor(0.10f, 0.18f, 0.16f, 1f);
        else if (zone == 1) shapes.setColor(0.055f, 0.075f, 0.12f, 1f);
        else if (zone == 2) shapes.setColor(0.28f, 0.39f, 0.48f, 1f);
        else shapes.setColor(0.19f, 0.065f, 0.035f, 1f);
        shapes.rect(x - 600f, 90f, 2200f, 450f);

        // Distant silhouettes vary by region.
        if (zone == 0) {
            shapes.setColor(0.12f, 0.21f, 0.18f, 1f);
            for (int i = 0; i < 14; i++) {
                float px = x - 500f + i * 180f;
                shapes.triangle(px, 90f, px + 95f, 390f + (i % 3) * 35f, px + 190f, 90f);
            }
        } else if (zone == 1) {
            shapes.setColor(0.025f, 0.035f, 0.065f, 1f);
            for (int i = 0; i < 12; i++) {
                float px = x - 500f + i * 210f;
                shapes.triangle(px, 90f, px + 105f, 330f + (i % 2) * 45f, px + 210f, 90f);
            }
        } else if (zone == 2) {
            shapes.setColor(0.68f, 0.76f, 0.81f, 1f);
            for (int i = 0; i < 10; i++) {
                float px = x - 480f + i * 250f;
                shapes.triangle(px, 90f, px + 125f, 405f + (i % 2) * 55f, px + 250f, 90f);
            }
        } else {
            shapes.setColor(0.28f, 0.095f, 0.045f, 1f);
            for (int i = 0; i < 10; i++) {
                float px = x - 480f + i * 250f;
                shapes.triangle(px, 90f, px + 125f, 360f + (i % 3) * 45f, px + 250f, 90f);
            }
        }

        shapes.setColor(0.20f, 0.17f, 0.12f, 1f);
        shapes.rect(x - 600f, 0f, 2200f, 90f);
        if (zone == 2) shapes.setColor(0.78f, 0.83f, 0.86f, 1f);
        else if (zone == 3) shapes.setColor(0.48f, 0.15f, 0.055f, 1f);
        else shapes.setColor(0.27f, 0.32f, 0.21f, 1f);
        shapes.rect(x - 600f, 88f, 2200f, 12f);

        shapes.setColor(0.28f, 0.22f, 0.15f, 1f);
        float platformOrigin = (float) Math.floor((x - 250f) / 1040f) * 1040f;
        for (int i = 0; i < 8; i++) {
            float px = platformOrigin + i * 260f;
            float py = 176f + (i % 2) * 32f;
            shapes.rect(px, py - 18f, 145f, 18f);
        }

        // Temporary player silhouette and action effect.
        shapes.setColor(0.055f, 0.065f, 0.075f, 1f);
        shapes.rect(x, y, 34f, 65f);
        shapes.circle(x + 17f, y + 78f, 17f);
        shapes.setColor(0.65f, 0.08f, 0.055f, 1f);
        shapes.triangle(x + 9f, y + 65f, x - 35f, y + 42f, x + 23f, y + 60f);
        shapes.rect(x + 28f, y + 43f, 29f, 6f);
        if (actionTimer > 0f) {
            shapes.setColor(0.85f, 0.85f, 0.75f, 1f);
            shapes.arc(x + 48f, y + 45f, 58f, -35f, 105f, 24);
        }

        shapes.setColor(1f, 0.72f, 0.12f, 1f);
        shapes.circle(x + (nextCoinAt - x), 135f, 10f);
        shapes.end();
    }

    private void drawUi() {
        shapes.setProjectionMatrix(uiProjection);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(0.06f, 0.07f, 0.08f, 0.82f);
        shapes.rect(20f, 18f, 230f, 98f);
        shapes.rect(780f, 18f, 165f, 98f);
        shapes.setColor(0.86f, 0.88f, 0.85f, 1f);
        shapes.rect(48f, 60f, 48f, 7f);
        shapes.rect(68f, 40f, 7f, 48f);
        shapes.rect(165f, 60f, 48f, 7f);
        shapes.rect(185f, 40f, 7f, 48f);
        shapes.circle(826f, 67f, 22f);
        shapes.circle(907f, 67f, 22f);
        shapes.end();

        String[] names = {"FOREST", "CAVE", "SNOW MOUNTAIN", "VOLCANIC FORTRESS"};
        batch.setProjectionMatrix(uiProjection);
        batch.begin();
        font.setColor(1f, 1f, 1f, 1f);
        font.draw(batch, "NINJA ADVENTURE  |  " + names[zone], 24f, 516f);
        font.draw(batch, "HP " + health + "     COINS " + coins, 735f, 516f);
        font.draw(batch, "MOVE", 87f, 34f);
        font.draw(batch, "JUMP", 807f, 34f);
        font.draw(batch, "ACTION", 880f, 34f);
        font.draw(batch, "A/D or arrows  |  SPACE = jump  |  J = action", 300f, 480f);
        batch.end();
    }

    @Override public void dispose() {
        shapes.dispose();
        batch.dispose();
        font.dispose();
    }
}
