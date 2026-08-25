package com.leo.uhf.rfid.model;

/**
 * 表示一次盘点返回的原始标签信息。
 */
public final class Tag {
    public final String id;
    public final String data;
    public final int rssi;
    public final int tagType;
    public final int count;
    public final String chipModel;
    public final int tidPrefix;

    public Tag(String id, String data, int rssi, int tagType, int count) {
        this(id, data, rssi, tagType, count, "", 0);
    }

    public Tag(String id, String data, int rssi, int tagType, int count,
            String chipModel, int tidPrefix) {
        this.id = id;
        this.data = data;
        this.rssi = rssi;
        this.tagType = tagType;
        this.count = count;
        this.chipModel = chipModel == null ? "" : chipModel;
        this.tidPrefix = tidPrefix;
    }
}
