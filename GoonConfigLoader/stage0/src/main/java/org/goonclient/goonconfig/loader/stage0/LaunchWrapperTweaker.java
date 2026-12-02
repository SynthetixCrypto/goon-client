package org.goonclient.goonconfig.loader.stage0;

import java.io.File;
import java.util.List;

import net.minecraft.launchwrapper.ITweaker;
import net.minecraft.launchwrapper.Launch;
import net.minecraft.launchwrapper.LaunchClassLoader;

/**
 * A {@link net.minecraft.launchwrapper.Launch LaunchWrapper}
 * {@link ITweaker Tweaker} for GoonConfig Loader.
 *
 * @author xtrm
 */
@SuppressWarnings("unused")
public class LaunchWrapperTweaker implements ITweaker {
	private final Stage0Loader stage0Loader;
	public LaunchWrapperTweaker() {
		LaunchClassLoader classLoader = Launch.classLoader;

		classLoader.addClassLoaderExclusion("org.goonclient.goonconfig.loader.");

		(stage0Loader = new Stage0Loader(new LaunchWrapperCapabilities())).load();
	}

    @Override
    public void injectIntoClassLoader(LaunchClassLoader classLoader) {
		stage0Loader.postLoad();
    }

    //@formatter:off
    @Override public void acceptOptions(List<String> args, File gameDir, File assetsDir, String profile) {}
    @Override public String getLaunchTarget() { throw new UnsupportedOperationException("Not supposed to get this far."); }
    @Override public String[] getLaunchArguments() { return new String[0]; }
    //@formatter:on
}
