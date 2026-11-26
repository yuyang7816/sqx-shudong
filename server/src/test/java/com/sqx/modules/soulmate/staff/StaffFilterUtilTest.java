package com.sqx.modules.soulmate.staff;

import com.sqx.modules.soulmate.staff.util.StaffFilterUtil;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class StaffFilterUtilTest {

    @Test
    public void filtersGenderAndZodiac() {
        Assertions.assertTrue(StaffFilterUtil.matchGender(2, "female"));
        Assertions.assertFalse(StaffFilterUtil.matchGender(1, "female"));
        Assertions.assertTrue(StaffFilterUtil.matchZodiac("gemini", "gemini"));
        Assertions.assertFalse(StaffFilterUtil.matchZodiac("pisces", "gemini"));
    }

    @Test
    public void filtersServiceAndKeyword() {
        List<String> services = Arrays.asList("chat", "voice");
        Assertions.assertTrue(StaffFilterUtil.matchService(services, "chat"));
        Assertions.assertFalse(StaffFilterUtil.matchService(services, "play"));
        Assertions.assertTrue(StaffFilterUtil.matchKeyword("沐沐", Collections.singletonList("治愈音"), "沐"));
        Assertions.assertFalse(StaffFilterUtil.matchKeyword("阿星", Collections.singletonList("陪玩"), "沐"));
    }

    @Test
    public void podiumOrderIsTwoOneThree() {
        List<String> names = Arrays.asList("first", "second", "third");
        List<String> podium = StaffFilterUtil.toPodiumOrder(names);
        Assertions.assertEquals(Arrays.asList("second", "first", "third"), podium);
    }

    @Test
    public void zodiacLabelMapsChinese() {
        Assertions.assertEquals("双子座", StaffFilterUtil.zodiacLabel("gemini"));
    }
}
