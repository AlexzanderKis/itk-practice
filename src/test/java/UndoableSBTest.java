import org.example.UndoableSB;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class UndoableSBTest {

    private UndoableSB undoableSB;

    @BeforeEach
    void setUpBuilder() {
        undoableSB = new UndoableSB(2);
        undoableSB.append("11");
        undoableSB.append("ab");
    }

    @Test
    void appendStringTest() {

        undoableSB.append("22");

        assertEquals("11ab22", undoableSB.toString());

    }

    @Test
    void undoLastTest() {

        undoableSB.undo();

        assertEquals("11", undoableSB.toString());
    }

    @Test
    void undoMultipleTest() {

        undoableSB.undo();
        undoableSB.undo();

        assertEquals("", undoableSB.toString());
    }

    @Test
    void undoToMaxHistorySizeTest() {

        undoableSB.append("33");

        assertEquals("11ab33", undoableSB.toString());

        assertTrue(undoableSB.undo());
        assertEquals("11ab", undoableSB.toString());

        assertTrue(undoableSB.undo());
        assertEquals("11", undoableSB.toString());

        assertFalse(undoableSB.undo());
        assertEquals("11", undoableSB.toString());
    }

    @Test
    void undoEmptyTest() {

        assertTrue(undoableSB.undo());
        assertTrue(undoableSB.undo());
        assertFalse(undoableSB.undo());
        assertFalse(undoableSB.undo());

        assertEquals("", undoableSB.toString());
    }
}
