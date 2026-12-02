package org.goonclient.flashbacklegacy.shim.com.mojang.authlib.minecraft;

import org.goonclient.flashbacklegacy.shim.com.mojang.authlib.services.ProfileResult;

import java.util.UUID;

public interface SessionService {
    ProfileResult fetchProfile(UUID id, boolean requireSecure);
}
