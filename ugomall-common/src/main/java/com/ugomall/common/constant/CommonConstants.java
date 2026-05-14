package com.ugomall.common.constant;

/**
 * Global shared constants.
 */
public final class CommonConstants {

    private CommonConstants() {
    }

    /** User id header injected by gateway */
    public static final String HEADER_USER_ID = "X-User-Id";

    /** Username header injected by gateway */
    public static final String HEADER_USERNAME = "X-Username";

    /** Authorization header name */
    public static final String HEADER_AUTH = "Authorization";

    /** Bearer token prefix */
    public static final String TOKEN_PREFIX = "Bearer ";

    /** Redis key prefix */
    public static final String REDIS_KEY_PREFIX = "ugomall:";

    /** Auth refresh token session key prefix */
    public static final String AUTH_REFRESH_KEY_PREFIX = REDIS_KEY_PREFIX + "auth:refresh:";

    /** Access token blacklist key prefix */
    public static final String AUTH_ACCESS_BLACKLIST_KEY_PREFIX = REDIS_KEY_PREFIX + "auth:blacklist:access:";
}
