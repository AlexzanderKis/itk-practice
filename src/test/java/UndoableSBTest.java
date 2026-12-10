import org.example.UndoableSB;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class UndoableSBTest {

    @BeforeEach
    void setUpBuilder() {

    }

    @Test
    void appendStringTest() {

        UndoableSB undoableSB = new UndoableSB(10);

        undoableSB.append("11");

        assertEquals("11", undoableSB.toString());

    }

    @Test
    void undoToMaxHistorySizeTest() {

        UndoableSB undoableSB = new UndoableSB(2);

        undoableSB.append("1");
        undoableSB.append("2");
        undoableSB.append("3");

        assertTrue(undoableSB.undo());
        assertEquals("12", undoableSB.toString());

        assertTrue(undoableSB.undo());
        assertEquals("1", undoableSB.toString());

        assertFalse(undoableSB.undo());
        assertEquals("1", undoableSB.toString());
    }

    @Test
    void undoLastTest() {

        UndoableSB undoableSB = new UndoableSB(10);

        undoableSB.append("1");
        undoableSB.append("2");
        undoableSB.append("3");
        undoableSB.append("4");

        undoableSB.undo();

        assertEquals("123", undoableSB.toString());
    }

    @Test
    void undoMultipleTest() {
        UndoableSB undoableSB = new UndoableSB(10);

        undoableSB.append("a");
        undoableSB.append("b");
        undoableSB.append("c");
        undoableSB.append("d");

        undoableSB.undo();
        undoableSB.undo();
        undoableSB.undo();

        assertEquals("a", undoableSB.toString());
    }

    @Test
    void undoEmptyTest() {

        UndoableSB undoableSB = new UndoableSB(10);

        undoableSB.append("1");
        undoableSB.append("2");

        assertTrue(undoableSB.undo());
        assertTrue(undoableSB.undo());
        assertFalse(undoableSB.undo());
        assertFalse(undoableSB.undo());

        assertEquals("", undoableSB.toString());
    }
}
