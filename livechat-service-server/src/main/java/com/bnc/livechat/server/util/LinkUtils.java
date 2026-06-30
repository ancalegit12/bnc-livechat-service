package com.bnc.livechat.server.util;

import org.apache.http.client.utils.URIBuilder;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Map;

/**
 * @program:
 * @description:
 * @author: jiangyg
 * @create: 2022/3/1816:50
 */
public class LinkUtils {

    public static String urlAddParam(String originalLink, String name, String value){
        try {
            URI uri = new URIBuilder(originalLink).addParameter(name, value).build();
            return uri.toString();
        } catch (URISyntaxException e) {
            return originalLink;
        }
    }

    public static String urlAddParams(String originalLink, Map<String,String> params){
        try {
            if (params.isEmpty()){
                return originalLink;
            }

            URIBuilder uriBuilder = new URIBuilder(originalLink);

            for (Map.Entry<String, String> next : params.entrySet()) {
                uriBuilder.addParameter(next.getKey(), next.getValue());
            }

            return uriBuilder.build().toString();

        } catch (Exception e) {
            return originalLink;
        }
    }
}
