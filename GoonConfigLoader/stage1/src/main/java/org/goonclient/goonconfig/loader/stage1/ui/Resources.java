package org.goonclient.goonconfig.loader.stage1.ui;

import lombok.SneakyThrows;

import org.goonclient.goonconfig.loader.base.Capabilities;

import javax.imageio.ImageIO;

import java.awt.*;
import java.io.IOException;
import java.util.Objects;

public class Resources {

	private static Class<?> assetsClass;

	private Resources() {}

	@SneakyThrows
	public static void loadAssetsClass(Capabilities.RuntimeAccess runtimeAccess) {
		assetsClass = runtimeAccess.getClassLoader().loadClass("org.goonclient.goonconfig.loader.assets.AssetsImpl");
	}

	static Image getIcon() {
		try {
			return ImageIO.read(Objects.requireNonNull(assetsClass.getResourceAsStream("/assets/goonconfig-loader/goonconfig-icon.png")));
		} catch (Exception ignored) {
			return null;
		}
	}

	static Font getFont() {
		try {
			return Font.createFont(Font.TRUETYPE_FONT, Objects.requireNonNull(assetsClass.getResourceAsStream("/assets/goonconfig-loader/Poppins-Regular.ttf")));
		} catch (FontFormatException | IOException e) {
			e.printStackTrace();
		} catch (Exception ignored) {

		}
		return new Font("Arial", Font.PLAIN, 13);
	}

	static Image getLogo() {
		try {
			return ImageIO.read(Objects.requireNonNull(assetsClass.getResourceAsStream("/assets/goonconfig-loader/goonconfig.png")));
		} catch (Exception ignored) {
			return null;
		}
	}

}
