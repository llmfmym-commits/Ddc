package com.example.ninja;
import android.os.Bundle;
import com.badlogic.gdx.backends.android.AndroidApplication;
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration;
public class MainActivity extends AndroidApplication {
 @Override public void onCreate(Bundle state) {
  super.onCreate(state);
  AndroidApplicationConfiguration config = new AndroidApplicationConfiguration();
  config.useImmersiveMode = true;
  config.useAccelerometer = false;
  config.useCompass = false;
  initialize(new NinjaGame(), config);
 }
}
