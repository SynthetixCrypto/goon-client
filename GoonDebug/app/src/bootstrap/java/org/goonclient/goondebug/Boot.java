package org.goonclient.goondebug;

import java.awt.GraphicsEnvironment;
import java.lang.reflect.Method;

public final class Boot {

    private static final int REQUIRED = 21;
    private static final String DOWNLOAD = "https://adoptium.net/";

    public static void main(String[] args) throws Exception {
        int version = majorVersion();
        if (version > 0 && version < REQUIRED) {
            complain(version);
            System.exit(3);
            return;
        }
        Class<?> main = Class.forName("org.goonclient.goondebug.Main");
        Method entry = main.getMethod("main", String[].class);
        entry.invoke(null, (Object) args);
    }

    private static void complain(int version) {
        String message = "GoonDebug needs Java " + REQUIRED + " or newer.\n\n"
                + "This is Java " + version + ", at " + System.getProperty("java.home") + "\n\n"
                + "Install a current Java from " + DOWNLOAD + " and start it again.";
        System.err.println(message);

        try {
            if (!GraphicsEnvironment.isHeadless()) {
                javax.swing.JOptionPane.showMessageDialog(null, message, "GoonDebug",
                        javax.swing.JOptionPane.ERROR_MESSAGE);
            }
        } catch (Throwable ignored) {
        }
    }

    private static int majorVersion() {
        String property = System.getProperty("java.specification.version", "");
        if (property.startsWith("1.")) {
            property = property.substring(2);
        }
        int dot = property.indexOf('.');
        if (dot > 0) {
            property = property.substring(0, dot);
        }
        try {
            return Integer.parseInt(property.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
