package com.lms.util;

import java.io.IOException;
import java.net.BindException;

public final class PortUtil {

    private PortUtil() {}

    public static boolean isAddressInUse(IOException e) {
        Throwable t = e;
        while (t != null) {
            if (t instanceof BindException) {
                return true;
            }
            String msg = t.getMessage();
            if (msg != null && msg.toLowerCase().contains("address already in use")) {
                return true;
            }
            t = t.getCause();
        }
        return false;
    }
}
