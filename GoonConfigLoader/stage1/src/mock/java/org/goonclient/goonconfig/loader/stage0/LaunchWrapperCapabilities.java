package org.goonclient.goonconfig.loader.stage0;

import org.goonclient.goonconfig.loader.base.Capabilities;

public class LaunchWrapperCapabilities implements Capabilities {
	@Override
	public RuntimeAccess getRuntimeAccess() {
		return null;
	}

	@Override
	public GameMetadata getGameMetadata() {
		return null;
	}
}
