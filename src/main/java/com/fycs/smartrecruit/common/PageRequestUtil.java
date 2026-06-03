package com.fycs.smartrecruit.common;

public final class PageRequestUtil {

    private static final int DEFAULT_PAGE_NO = 1;
    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 100;

    private PageRequestUtil() {
    }

    public static PageQuery normalize(Integer pageNo, Integer pageSize) {
        return normalize(pageNo, pageSize, DEFAULT_PAGE_SIZE, MAX_PAGE_SIZE);
    }

    public static PageQuery normalize(Integer pageNo, Integer pageSize, int defaultPageSize, int maxPageSize) {
        int safeDefaultPageSize = defaultPageSize < 1 ? DEFAULT_PAGE_SIZE : defaultPageSize;
        int safeMaxPageSize = maxPageSize < 1 ? MAX_PAGE_SIZE : maxPageSize;

        int safePageNo = pageNo == null || pageNo < 1 ? DEFAULT_PAGE_NO : pageNo;
        int safePageSize = pageSize == null || pageSize < 1 ? safeDefaultPageSize : Math.min(pageSize, safeMaxPageSize);
        int safeOffset = (safePageNo - 1) * safePageSize;
        return new PageQuery(safePageNo, safePageSize, safeOffset);
    }

    public static int normalizeLimit(Integer limit, int defaultLimit, int maxLimit) {
        int safeDefaultLimit = defaultLimit < 1 ? 20 : defaultLimit;
        int safeMaxLimit = maxLimit < 1 ? 100 : maxLimit;
        if (limit == null || limit < 1) {
            return safeDefaultLimit;
        }
        return Math.min(limit, safeMaxLimit);
    }

    public record PageQuery(int pageNo, int pageSize, int offset) {
    }
}
