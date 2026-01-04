package com.gizwits.lease.util;

import com.gizwits.lease.model.Position;
import lombok.extern.log4j.Log4j;
import lombok.extern.slf4j.Slf4j;

import java.awt.geom.Rectangle2D;
import java.util.*;

/**
 * @author yuqing
 * @date 2018-04-23
 */
@Slf4j
public class GeoUtil {

    public static final double pi = 3.1415926535897932384626;
    public static final double a = 6378245.0;
    public static final double ee = 0.00669342162296594323;

    public static final double RADIUS = 6371;

    public static double deg2rad(double degree) {
        return degree * pi / 180;
    }

    public static double rad2degree(double radian) {
        return radian * 180 / pi;
    }

    public static double dinstance(double lat1, double lng1, double lat2, double lng2) {
        return Math.acos(Math.sin(lat1) * Math.sin(lat2) + Math.cos(lat1) * Math.cos(lat2) * Math.cos(lng1 - lng2)) * RADIUS;
    }

    /**
     * 生成一个可以覆盖(lat,lng)为中心，distance为半径的圆的矩形
     * @param lat
     * @param lng
     * @param distance 半径，单位是：KM
     * @return
     */
    public static Rectangle2D rectangle(double lat, double lng, double distance) {
        double minX, maxX, minY, maxY;
        minY = lat - rad2degree(distance / RADIUS);
        maxY = lat + rad2degree(distance / RADIUS);
        minX = lng - rad2degree(distance / RADIUS / Math.cos(deg2rad(lat)));
        maxX = lng + rad2degree(distance / RADIUS / Math.cos(deg2rad(lat)));
        Rectangle2D rectangle = new Rectangle2D.Double(minX, minY, maxX - minX, maxY - minY);
        return rectangle;
    }

    public static Map<String, String[]> decodeGpsStandardProtocol(byte[] bytes) {
        Map<String, String[]> allProtocol = new HashMap<>();
        int i = 0;
        while (i + 2 < bytes.length) {
            int start = i + 2;
            int end = start + bytes[i] * 100 + bytes[i + 1];
            if (end <= bytes.length) {
                byte[] protocolBytes = Arrays.copyOfRange(bytes, start, end);
                String[] protocolStr = new String(protocolBytes).split(",");
                if (protocolStr.length > 0) {
                    allProtocol.put(protocolStr[0], protocolStr);
                }
            }
            i = end;
        }
        return allProtocol;
    }

    public static Position getPositionFromGpsStandardProtocol(byte[] bytes) {
        Double longitude;
        Double latitude;

        String[] gpgga = decodeGpsStandardProtocol(bytes).get("$GPGGA");
        if (gpgga != null && gpgga.length > 4) {
            log.warn("gpgga:{},bytes:{},----{},{}", gpgga, bytes, gpgga[4], gpgga[2]);
            longitude = Double.parseDouble(gpgga[4]) / 100.0;
            latitude = Double.parseDouble(gpgga[2]) / 100.0;

            return new Position(longitude, latitude);
            /*return new Position(Double.parseDouble(gpgga[4])/100.0, Double.parseDouble(gpgga[2])/100.0);*/
        }
        String[] gngga = decodeGpsStandardProtocol(bytes).get("$GNGGA");
        log.warn("gngga:{},bytes:{},----{},{}", gngga, bytes, gngga[4], gngga[2]);
        if (gngga != null && gngga.length > 4) {
            longitude = Double.parseDouble(gngga[4]);
            latitude = Double.parseDouble(gngga[2]);
            Double longitude2 = Double.parseDouble(longitude.toString().substring(0, 3)) + ((Double.parseDouble(longitude.toString().substring(3, longitude.toString().length())) + 0.25) / 60);
            Double latitude2 = Double.parseDouble(latitude.toString().substring(0, 2)) + ((Double.parseDouble(latitude.toString().substring(2, latitude.toString().length())) + 0.25) / 60);
            return new Position(longitude2, latitude2);
        }
        return null;
    }
    /**
     * 84 to 火星坐标系 (GCJ-02) World Geodetic System ==> Mars Geodetic System
     * WGS-84坐标转换为GCJ-02坐标
     * @param lat   转前纬度
     * @param lon   转前经度
     * @return GCJ-02坐标
     */
    public static Position gps84_To_Gcj02(double lat, double lon) {
        if (outOfChina(lat, lon)) {
            return null;
        }
        double dLat = transformLat(lon - 105.0, lat - 35.0);
        double dLon = transformLon(lon - 105.0, lat - 35.0);
        double radLat = lat / 180.0 * pi;
        double magic = Math.sin(radLat);
        magic = 1 - ee * magic * magic;
        double sqrtMagic = Math.sqrt(magic);
        dLat = (dLat * 180.0) / ((a * (1 - ee)) / (magic * sqrtMagic) * pi);
        dLon = (dLon * 180.0) / (a / sqrtMagic * Math.cos(radLat) * pi);
        double mgLat = lat + dLat;
        double mgLon = lon + dLon;
        return new Position(mgLon, mgLat);
    }

    /**
     * * 火星坐标系 (GCJ-02) to 84 * * @param lon * @param lat * @return
     * */
    public static Position gcj02_To_Gps84(double lat, double lon) {
        Position gps = transform(lat, lon);
        double longitude = lon * 2 - gps.getLongitude();
        double latitude = lat * 2 - gps.getLatitude();
        return new Position(longitude, latitude);
    }

    /**
     * 火星坐标系 (GCJ-02) 与百度坐标系 (BD-09) 的转换算法 将 GCJ-02 坐标转换成 BD-09 坐标
     *
     * @param gg_lat
     * @param gg_lon
     */
    public static Position gcj02_To_Bd09(double gg_lat, double gg_lon) {
        double z = Math.sqrt(gg_lon * gg_lon + gg_lat * gg_lat) + 0.00002 * Math.sin(gg_lat * pi);
        double theta = Math.atan2(gg_lat, gg_lon) + 0.000003 * Math.cos(gg_lon * pi);
        double bd_lon = z * Math.cos(theta) + 0.0065;
        double bd_lat = z * Math.sin(theta) + 0.006;
        return new Position(bd_lon, bd_lat);
    }

    /**
     * * 火星坐标系 (GCJ-02) 与百度坐标系 (BD-09) 的转换算法 * * 将 BD-09 坐标转换成GCJ-02 坐标 * * @param
     * bd_lat * @param bd_lon * @return
     */
    public static Position bd09_To_Gcj02(double bd_lat, double bd_lon) {
        double x = bd_lon - 0.0065, y = bd_lat - 0.006;
        double z = Math.sqrt(x * x + y * y) - 0.00002 * Math.sin(y * pi);
        double theta = Math.atan2(y, x) - 0.000003 * Math.cos(x * pi);
        double gg_lon = z * Math.cos(theta);
        double gg_lat = z * Math.sin(theta);
        return new Position(gg_lon, gg_lat);
    }

    /**
     * (BD-09)-->84
     * @param bd_lat
     * @param bd_lon
     * @return
     */
    public static Position bd09_To_Gps84(double bd_lat, double bd_lon) {
        Position gcj02 = bd09_To_Gcj02(bd_lat, bd_lon);
        return gcj02_To_Gps84(gcj02.getLatitude(),gcj02.getLongitude());

    }

    /**
     * (BD-09)-->84
     * @param bd_lat
     * @param bd_lon
     * @return
     */
    public static Position gps84_To_Bd09(double bd_lat, double bd_lon) {
        Position gcj02 = gps84_To_Gcj02(bd_lat, bd_lon);
        if (gcj02 == null) return null;
        return gcj02_To_Bd09(gcj02.getLatitude(), gcj02.getLongitude());

    }

    public static boolean outOfChina(double lat, double lon) {
        if (lon < 72.004 || lon > 137.8347)
            return true;
        if (lat < 0.8293 || lat > 55.8271)
            return true;
        return false;
    }

    public static Position transform(double lat, double lon) {
        if (outOfChina(lat, lon)) {
            return new Position(lon, lat);
        }
        double dLat = transformLat(lon - 105.0, lat - 35.0);
        double dLon = transformLon(lon - 105.0, lat - 35.0);
        double radLat = lat / 180.0 * pi;
        double magic = Math.sin(radLat);
        magic = 1 - ee * magic * magic;
        double sqrtMagic = Math.sqrt(magic);
        dLat = (dLat * 180.0) / ((a * (1 - ee)) / (magic * sqrtMagic) * pi);
        dLon = (dLon * 180.0) / (a / sqrtMagic * Math.cos(radLat) * pi);
        double mgLat = lat + dLat;
        double mgLon = lon + dLon;
        return new Position(mgLon, mgLat);
    }

    public static double transformLat(double x, double y) {
        double ret = -100.0 + 2.0 * x + 3.0 * y + 0.2 * y * y + 0.1 * x * y
                + 0.2 * Math.sqrt(Math.abs(x));
        ret += (20.0 * Math.sin(6.0 * x * pi) + 20.0 * Math.sin(2.0 * x * pi)) * 2.0 / 3.0;
        ret += (20.0 * Math.sin(y * pi) + 40.0 * Math.sin(y / 3.0 * pi)) * 2.0 / 3.0;
        ret += (160.0 * Math.sin(y / 12.0 * pi) + 320 * Math.sin(y * pi / 30.0)) * 2.0 / 3.0;
        return ret;
    }

    public static double transformLon(double x, double y) {
        double ret = 300.0 + x + 2.0 * y + 0.1 * x * x + 0.1 * x * y + 0.1
                * Math.sqrt(Math.abs(x));
        ret += (20.0 * Math.sin(6.0 * x * pi) + 20.0 * Math.sin(2.0 * x * pi)) * 2.0 / 3.0;
        ret += (20.0 * Math.sin(x * pi) + 40.0 * Math.sin(x / 3.0 * pi)) * 2.0 / 3.0;
        ret += (150.0 * Math.sin(x / 12.0 * pi) + 300.0 * Math.sin(x / 30.0
                * pi)) * 2.0 / 3.0;
        return ret;
    }
}
