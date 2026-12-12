import org.example.FrequencyAnalysis;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class FrequencyAnalysisTest {

    private FrequencyAnalysis frequencyAnalysis;
    String[] stringArray;
    Integer[] intArray;
    String[] strArrayWithNull;
    String[] oneStrElement;
    String[] emptyArray;


    @BeforeEach
    void setUpArrays() {

        frequencyAnalysis = new FrequencyAnalysis();

        stringArray = new String[]{"String", "Map", "Serial",
                "Iterator", "Iterator",
                "Builder", "Builder", "Builder"};

        intArray = new Integer[]{1, 1, 1, 2, 2, 3, 4};

        strArrayWithNull = new String[]{null,null,"a","b",null,"b"};

        oneStrElement = new String[]{"x"};

        emptyArray = new String[0];
    }

    @Test
    void stringArrayTest() {
        Map<String, Integer> expectedStrMap = Map.of(
                "Serial", 1,
                "Builder", 3,
                "Iterator",2,
                "String",1,
                "Map",1);

        assertEquals(expectedStrMap, frequencyAnalysis.arrayToMap(stringArray));
    }

    @Test
    void intArrayTest() {
        Map<Integer, Integer> expectedIntMap = Map.of(
                1, 3,
                2, 2,
                3, 1,
                4, 1);

        assertEquals(expectedIntMap, frequencyAnalysis.arrayToMap(intArray));
    }

    @Test
    void emptyMapTest(){
        assertTrue(frequencyAnalysis.arrayToMap(emptyArray).isEmpty());
    }

    @Test
    void nullTest(){
        assertTrue(frequencyAnalysis.arrayToMap(null).isEmpty());
    }

    @Test
    void nullKeyCountsTest(){
        Map<String, Integer> map = frequencyAnalysis.arrayToMap(strArrayWithNull);
        assertEquals(3, map.get(null));
        assertEquals(2, map.get("b"));
        assertEquals(1, map.get("a"));
    }

    @Test
    void singleElementTets(){
        assertEquals(Map.of("x",1), frequencyAnalysis.arrayToMap(oneStrElement));
    }
}
