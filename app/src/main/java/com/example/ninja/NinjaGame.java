package com.example.ninja;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

/** Playable landscape prototype: four themed zones, touch controls, jump and attack. */
public class NinjaGame extends ApplicationAdapter {
 private static final float W=960,H=540;
 private OrthographicCamera camera; private Viewport viewport;
 private ShapeRenderer shapes; private SpriteBatch batch; private BitmapFont font;
 private float x=150,y=104,vy=0,world=0; private boolean grounded=true;
 private int health=5,coins=0,zone=0; private float attack=0;
 private final Rectangle ground=new Rectangle(0,0,5000,90);
 private Rectangle left=new Rectangle(24,22,100,86),right=new Rectangle(140,22,100,86),
  jump=new Rectangle(790,22,72,86),hit=new Rectangle(870,22,72,86);
 @Override public void create(){
  camera=new OrthographicCamera(); viewport=new FitViewport(W,H,camera); shapes=new ShapeRenderer();
  batch=new SpriteBatch(); font=new BitmapFont(); font.getData().setScale(1.35f);
 }
 @Override public void resize(int width,int height){viewport.update(width,height,true);}
 @Override public void render(){
  float dt=Math.min(Gdx.graphics.getDeltaTime(),0.04f);
  update(dt);
  Gdx.gl.glClearColor(.035f,.055f,.065f,1); Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
  camera.position.set(x+W*.36f,H*.5f,0); camera.update(); shapes.setProjectionMatrix(camera.combined);
  drawWorld(); drawHud();
 }
 private boolean pressed(Rectangle r){for(int i=0;i<5;i++) if(Gdx.input.isTouched(i)){
  float sx=Gdx.input.getX(i)*W/Gdx.graphics.getWidth();
  float sy=H-Gdx.input.getY(i)*H/Gdx.graphics.getHeight();
  if(r.contains(sx,sy)) return true;
 } return false;}
 private void update(float dt){
  boolean l=Gdx.input.isKeyPressed(Input.Keys.LEFT)||Gdx.input.isKeyPressed(Input.Keys.A)||pressed(left);
  boolean r=Gdx.input.isKeyPressed(Input.Keys.RIGHT)||Gdx.input.isKeyPressed(Input.Keys.D)||pressed(right);
  if(l&&!r)x-=260*dt; if(r&&!l)x+=260*dt;
  boolean j=Gdx.input.isKeyJustPressed(Input.Keys.SPACE)||Gdx.input.isKeyJustPressed(Input.Keys.UP)||pressed(jump);
  if(j&&grounded){vy=610;grounded=false;}
  if(Gdx.input.isKeyJustPressed(Input.Keys.J)||pressed(hit)) attack=.22f;
  attack=Math.max(0,attack-dt); vy-=1500*dt; y+=vy*dt;
  if(y<=90){y=90;vy=0;grounded=true;}
  if(x>650+zone*1800){zone=Math.min(3,zone+1);}
  if(x>world+650){coins++;world+=430;}
  x=Math.max(0,x);
 }
 private void drawWorld(){
  shapes.begin(ShapeRenderer.ShapeType.Filled);
  // layered atmospheric sky and distant silhouettes
  shapes.setColor(.10f+.025f*zone,.18f-.015f*zone,.17f-.02f*zone,1); shapes.rect(x-600,90,2200,450);
  shapes.setColor(.13f,.20f,.18f,1);
  for(int i=0;i<14;i++){float px=x-500+i*180; shapes.triangle(px,90,px+95,390+(i%3)*35,px+190,90);}
  // terrain: textured-looking dark earth with moss/stone top
  shapes.setColor(.20f,.17f,.12f,1); shapes.rect(x-600,0,2200,90);
  shapes.setColor(zone==1?.35f:.23f,zone==2?.32f:.32f,zone==3?.22f:.18f,1); shapes.rect(x-600,88,2200,12);
  for(int i=0;i<8;i++){float px=x-450+i*290; shapes.setColor(.27f,.25f,.19f,1); shapes.rect(px,90,120,18); shapes.rect(px+30,108,58,8);}
  // platforms
  shapes.setColor(.28f,.22f,.15f,1); for(int i=0;i<4;i++){float px=x+180+i*260; shapes.rect(px,190+(i%2)*65,145,18);}
  // ninja silhouette and red scarf
  shapes.setColor(.055f,.065f,.075f,1); shapes.rect(x,y,34,65); shapes.circle(x+17,y+78,17);
  shapes.setColor(.65f,.08f,.055f,1); shapes.triangle(x+9,y+65,x-35,y+42,x+23,y+60);
  shapes.rect(x+28,y+43,29,6);
  if(attack>0){shapes.setColor(.85f,.85f,.75f,1); shapes.arc(x+48,y+45,58,-35,105,24);}
  // collectible
  shapes.setColor(1f,.72f,.12f,1); shapes.circle(x+world%400+270,135,10);
  // mobile controls
  shapes.setColor(.08f,.09f,.1f,.72f); shapes.rect(20,18,230,98); shapes.rect(780,18,165,98);
  shapes.setColor(.85f,.88f,.84f,1); shapes.rect(48,60,48,7); shapes.rect(68,40,7,48);
  shapes.rect(165,60,48,7); shapes.rect(185,40,7,48);
  shapes.circle(826,67,22); shapes.circle(907,67,22);
  shapes.end();
 }
 private void drawHud(){
  batch.setProjectionMatrix(camera.combined); batch.begin();
  font.setColor(1,1,1,1); String[] names={"FOREST","CAVE","MOUNTAIN","VOLCANIC FORTRESS"};
  font.draw(batch,"NINJA ADVENTURE   |   "+names[zone],x-420,510);
  font.draw(batch,"HP "+health+"     COINS "+coins,x+210,510);
  font.draw(batch,"MOVE",x-410,35); font.draw(batch,"JUMP",x+335,35); font.draw(batch,"ATTACK",x+410,35);
  font.draw(batch,"A/D or arrows • SPACE jump • J attack",x-150,470);
  batch.end();
 }
 @Override public void dispose(){shapes.dispose();batch.dispose();font.dispose();}
}
