package com.xius.librarybuilder.agent.util;

import java.util.UUID;

public class SessionUtil {

    public static String createSessionId() {
        return UUID.randomUUID().toString();
    }
}
