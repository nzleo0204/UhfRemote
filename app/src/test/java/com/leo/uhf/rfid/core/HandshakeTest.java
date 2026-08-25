package com.leo.uhf.rfid.core;

import com.leo.uhf.rfid.model.*;
import com.leo.uhf.rfid.storage.*;
import com.leo.uhf.rfid.bridge.*;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.Test;

/**
 * 验证握手流程的模块校验、参数读取和缓存回退。
 */
public class HandshakeTest {
    @Test
    public void completesOnlyAfterModuleProtocolInventoryAndConfiguration() throws Exception {
        FakeGateway gateway = new FakeGateway();
        Handshake.Result result = Handshake.perform(gateway, gateway, gateway);
        assertEquals(ModuleSubtype.R2000_PLUS, result.moduleInfo.subtype);
        assertEquals(270, result.configuration.powerTenthsDbm);
        assertTrue(gateway.protocolSelected);
        assertTrue(gateway.inventoryConfigured);
    }

    @Test
    public void stopsInventoryBeforeReadingModuleInformation() throws Exception {
        FakeGateway gateway = new FakeGateway();

        Handshake.perform(gateway, gateway, gateway);

        assertTrue(gateway.stopInventoryCalled);
        assertFalse(gateway.moduleInfoReadBeforeInventoryStopped);
    }

    @Test(expected = ReaderException.class)
    public void failsWhenProtocolSelectionFails() throws Exception {
        FakeGateway gateway = new FakeGateway();
        gateway.protocolStatus = 9;
        Handshake.perform(gateway, gateway, gateway);
    }

    @Test(expected = ReaderException.class)
    public void failsWhenRm70xxInformationIsIncomplete() throws Exception {
        FakeGateway gateway = new FakeGateway();
        gateway.moduleInfo = new ModuleInfo(ModuleSubtype.R2000, 0,
                "board", "1.0", "", "2.0");
        Handshake.perform(gateway, gateway, gateway);
    }

    @Test
    public void configurationProgress_keepsInitialReadsButOmitsQ() {
        FakeGateway gateway = new FakeGateway();
        List<Progress> progress = new ArrayList<>();

        Config configuration = Handshake.readConfigurationStepwise(
                gateway, ModuleSubtype.R2000_PLUS, new InMemoryConfigurationStore(),
                progress::add);

        assertEquals(270, configuration.powerTenthsDbm);
        assertEquals(Arrays.asList(
                Progress.READING_POWER,
                Progress.READING_PROTOCOL,
                Progress.READING_SESSION,
                Progress.READING_BLF), progress);
    }

    @Test
    public void updatingParametersStartsAfterModuleInfoIsRead() throws Exception {
        FakeGateway gateway = new FakeGateway();

        Handshake.perform(gateway, gateway, gateway,
                new InMemoryConfigurationStore(), progress ->
                gateway.eventLog.add("progress:" + progress));

        assertTrue(gateway.eventLog.indexOf("moduleInfo") >= 0);
        assertTrue(gateway.eventLog.indexOf("moduleInfo")
                < gateway.eventLog.indexOf("progress:" + Progress.UPDATING_PARAMETERS));
        assertTrue(gateway.eventLog.indexOf("progress:" + Progress.UPDATING_PARAMETERS)
                < gateway.eventLog.indexOf("setProtocol"));
    }

    @Test
    public void serialHandshakeAcceptsDirectModuleWithoutBoardInformation() throws Exception {
        FakeGateway gateway = new FakeGateway();
        gateway.moduleInfo = new ModuleInfo(
                ModuleSubtype.R2000, 0, "", "", "direct-sn", "direct-version");

        Handshake.Result result = Handshake.perform(gateway, gateway, gateway,
                new InMemoryConfigurationStore(), ignored -> {}, ConnectionType.SERIAL);

        assertEquals(ModuleSubtype.R2000, result.moduleInfo.subtype);
    }

    private static final class InMemoryConfigurationStore implements ConfigStore {
        private Config configuration;
        private int selected;

        @Override public void saveConfiguration(ModuleSubtype subtype, Config value) {
            configuration = value;
        }
        @Override public Config loadConfiguration(ModuleSubtype subtype) {
            return configuration;
        }
        @Override public void saveSelected(ModuleSubtype subtype, int value) { selected = value; }
        @Override public int loadSelected(ModuleSubtype subtype) { return selected; }
    }

    private static final class FakeGateway implements TransportBridge,
            ConfigurationBridge, InventoryBridge, TagBridge {
        boolean protocolSelected;
        boolean inventoryConfigured;
        boolean stopInventoryCalled;
        boolean moduleInfoReadBeforeInventoryStopped;
        int protocolStatus;
        List<String> eventLog = new ArrayList<>();
        ModuleInfo moduleInfo = new ModuleInfo(
                ModuleSubtype.R2000_PLUS, 3, "board", "1.0", "rf", "2.0");

        @Override public ModuleInfo readModuleInfo() {
            moduleInfoReadBeforeInventoryStopped = !stopInventoryCalled;
            eventLog.add("moduleInfo");
            return moduleInfo;
        }
        @Override public int setProtocol(TagProtocol protocol) {
            protocolSelected = true;
            eventLog.add("setProtocol");
            return protocolStatus;
        }
        @Override public int applyInventoryParams(TagProtocol protocol, int area, int address,
                int wordLen) { inventoryConfigured = true; return 0; }
        @Override public Config readConfiguration(ModuleSubtype subtype) {
            return new Config(270, 1, 1, 1, 0, true, 4);
        }
        @Override public int initialize() { return 0; }
        @Override public void deinitialize() {}
        @Override public void useRm70xx() {}
        @Override public void setTransport(ConnectionType transport) {}
        @Override public int connectNetwork(String address, int port) { return 0; }
        @Override public int closeNetwork() { return 0; }
        @Override public int openSerial(String path, int baudRate) { return 0; }
        @Override public int closeSerial() { return 0; }
        @Override public void setOutboundDataListener(OutboundDataListener listener) {}
        @Override public void pushRemoteData(byte[] data) {}
        @Override public int startInventory(int mode, int maskFlag) { return 0; }
        @Override public int stopInventory() { stopInventoryCalled = true; return 0; }
        @Override public void setInventoryListener(InventoryListener listener) {}
        @Override public void setInventoryStopListener(InventoryStopListener listener) {}
        @Override public int setLowPowerScheduler(int highPerformanceTime, int inventoryOnTime,
                int inventoryOffTime) { return 0; }
        @Override public int setPowerTenthsDbm(int powerTenthsDbm) { return 0; }
        @Override public int setBlfProfile(int profile) { return 0; }
        @Override public int setSession(ModuleSubtype subtype, int session, int target,
                int selected) { return 0; }
        @Override public Integer getPowerTenthsDbm() { return 270; }
        @Override public Integer getBlfProfile() { return 1; }
        @Override public int[] getQueryValues(ModuleSubtype subtype) { return new int[]{1, 0, 0}; }
        @Override public QParams getQParams(ModuleSubtype subtype) {
            return QParams.dynamic(4, 0, 15, 0, 1, 1);
        }
        @Override public int setInventoryArea(int area, int address, int wordLen) { return 0; }
        @Override public int[] getInventoryArea() { return new int[]{0, 0, 0}; }
        @Override public int applyInventoryMask(TagProtocol protocol, ModuleSubtype subtype,
                InventoryMaskConfig config) { return 0; }
        @Override public int clearInventoryMask(TagProtocol protocol, ModuleSubtype subtype,
                int selected) { return 0; }
        @Override public int setTargetMask(TagProtocol protocol, ModuleSubtype subtype,
                Tag tag) { return 0; }
        @Override public int clearTargetMask(TagProtocol protocol, ModuleSubtype subtype,
                int selected) { return 0; }
        @Override public TagReadResult readTag(TagProtocol protocol, int length, int address, int bank, byte[] password, int timeoutMs) { return new TagReadResult(null, null, 0); }
        @Override public int writeTag(TagProtocol protocol, int length, int address, int bank, byte[] password, byte[] data, int timeoutMs) { return 0; }
        @Override public int lockTag(byte[] password, int bank, int policy, int timeoutMs) { return 0; }
        @Override public int killTag(byte[] accessPassword, byte[] killPassword, int timeoutMs) { return 0; }
    }
}
