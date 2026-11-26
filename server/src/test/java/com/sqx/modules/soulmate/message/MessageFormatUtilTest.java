package com.sqx.modules.soulmate.message;

import com.sqx.modules.soulmate.message.util.MessageFormatUtil;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class MessageFormatUtilTest {

    @Test
    public void mapMessageType_roundTrip() {
        Assertions.assertEquals("text", MessageFormatUtil.mapMessageTypeToUi("1"));
        Assertions.assertEquals("image", MessageFormatUtil.mapMessageTypeToUi("2"));
        Assertions.assertEquals("voice", MessageFormatUtil.mapMessageTypeToUi("3"));
        Assertions.assertEquals("1", MessageFormatUtil.mapUiTypeToLegacy("text"));
        Assertions.assertEquals("3", MessageFormatUtil.mapUiTypeToLegacy("voice"));
    }

    @Test
    public void previewFromLegacyType_mapsVoice() {
        Assertions.assertEquals("[语音]", MessageFormatUtil.previewFromLegacyType("3", "ignored"));
        Assertions.assertEquals("hello", MessageFormatUtil.previewFromLegacyType("1", "hello"));
    }

    @Test
    public void formatDisplayTime_parsesFullDateTime() {
        String display = MessageFormatUtil.formatDisplayTime("2026-06-09 14:31:00");
        Assertions.assertNotNull(display);
        Assertions.assertFalse(display.isEmpty());
    }

    @Test
    public void nextSessionNo_hasPrefix() {
        Assertions.assertTrue(MessageFormatUtil.nextSessionNo().startsWith("CS"));
    }
}
