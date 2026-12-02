# GoonConfig Mod Toggles

A single interface that lets a mod put its own on/off switch on its card in GoonConfig, without depending on
GoonConfig at runtime.

```kotlin
dependencies {
    compileOnly("org.goonclient.goonconfig:mod-toggles:1.0.0")
}
```

```java
public class MyModToggle implements ModToggle {
    @Override
    public boolean isEnabled() {
        return MyConfig.enabled;
    }

    @Override
    public void setEnabled(boolean enabled) {
        MyConfig.enabled = enabled;
        MyConfig.save();
    }
}
```

```json
"entrypoints": {
  "goonconfig:toggle": ["com.example.MyModToggle"]
}
```

The class is only loaded when GoonConfig asks for the entrypoint, so nothing breaks when GoonConfig is not installed.
Keep it out of classes the mod loads on its own.
