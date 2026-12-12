package bg.sofia.uni.fmi.mjt.vibe.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class CapabilityGapTest {

    @Test
    public void testConstructorAllowsZeroUnlockedPrompts() {
        CapabilityGap gap = new CapabilityGap(Capability.CODING, 0);

        assertEquals(0, gap.unlockedPromptCount(),
                "Expected zero unlocked prompts to be valid");
    }

    @Test
    public void testConstructorThrowsWithNullCapability() {
        assertThrows(IllegalArgumentException.class,
                () -> new CapabilityGap(null, 1),
                "Expected constructor to reject a null capability");
    }

    @Test
    public void testConstructorThrowsWithNegativeUnlockedCount() {
        assertThrows(IllegalArgumentException.class,
                () -> new CapabilityGap(Capability.CODING, -1),
                "Expected constructor to reject a negative unlocked prompt count");
    }
}
