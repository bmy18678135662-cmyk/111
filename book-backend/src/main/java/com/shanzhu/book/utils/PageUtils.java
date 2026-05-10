package com.shanzhu.book.utils;

import java.util.Map;

public class PageUtils {

    public static void parsePageParams(Map<String, Object> params) {
        int page = 0;
        int size = 10;

        String pageStr = getParamAsString(params, "page");
        String limitStr = getParamAsString(params, "limit");
        if (pageStr == null || pageStr.isEmpty()) {
            pageStr = getParamAsString(params, "pageNum");
        }
        if (limitStr == null || limitStr.isEmpty()) {
            limitStr = getParamAsString(params, "pageSize");
        }
        
        if (pageStr != null && !pageStr.isEmpty()) {
            try {
                page = Integer.parseInt(pageStr);
            } catch (NumberFormatException e) {
                page = 0;
            }
        }
        
        if (limitStr != null && !limitStr.isEmpty()) {
            try {
                size = Integer.parseInt(limitStr);
            } catch (NumberFormatException e) {
                size = 10;
            }
        }

        if (page > 0) {
            page = page - 1;
        }
        page = Math.max(page, 0);
        size = Math.max(size, 1);
        params.put("begin", page * size);
        params.put("size", size);
    }

    private static String getParamAsString(Map<String, Object> params, String key) {
        Object value = params.get(key);
        return value == null ? null : String.valueOf(value);
    }

}
