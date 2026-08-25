package com.leo.uhf.rfid.core;

import com.leo.uhf.rfid.model.*;
import com.leo.uhf.rfid.util.HexCodec;
import com.leo.uhf.rfid.bridge.TagBridge;
import com.leo.uhf.rfid.core.StatePublisher;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * 管理当前目标标签、单标签掩码及直接标签操作。
 */
public final class TagOperations {
    private final TagBridge gateway;
    private final StatePublisher publisher;

    private volatile Tag currentTag;
    private volatile InventoryMaskConfig singleTagMask;

    public TagOperations(@NonNull TagBridge gateway,
            @NonNull StatePublisher publisher) {
        this.gateway = gateway;
        this.publisher = publisher;
    }

    @Nullable
    public Tag getCurrentTag() {
        return currentTag;
    }

    @Nullable
    public InventoryMaskConfig getSingleTagMask() {
        return singleTagMask;
    }

    public void setSingleTagMask(@Nullable InventoryMaskConfig config) {
        singleTagMask = config;
        publisher.publishSingleTagMask(config);
    }

    public void clearCurrentTag() {
        if (singleTagMask != null) { setSingleTagMask(null); }
        if (currentTag != null) {
            currentTag = null;
            publisher.publishCurrentTag(null);
        }
    }

    public TagReadResult read(TagProtocol protocol, int length, int address, int bank, byte[] password)
            throws ReaderException {
        TagReadResult result = gateway.readTag(protocol, length, address, bank, password, 2000);
        byte[] epc = result.getEpc();
        if (epc.length == 0 && protocol == TagProtocol.ISO_18000_6C && bank == 1) {
            epc = result.getData();
        }
        if (epc.length > 0) {
            Tag tag = new Tag(HexCodec.encode(epc, epc.length), "", result.getRssi(),
                    0, 1, result.getChipModel(), result.getTidPrefix());
            currentTag = tag;
            publisher.publishCurrentTag(tag);
        }
        return result;
    }

    public int write(TagProtocol protocol, int length, int address, int bank, byte[] password,
            byte[] data) {
        return gateway.writeTag(protocol, length, address, bank, password, data, 2500);
    }

    public int lock(byte[] password, int bank, int policy) {
        return gateway.lockTag(password, bank, policy, 2500);
    }

    public int kill(byte[] accessPassword, byte[] killPassword) {
        return gateway.killTag(accessPassword, killPassword, 2500);
    }
}
