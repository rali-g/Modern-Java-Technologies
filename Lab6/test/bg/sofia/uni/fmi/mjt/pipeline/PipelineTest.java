package bg.sofia.uni.fmi.mjt.pipeline;

import bg.sofia.uni.fmi.mjt.pipeline.stage.Stage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;


class PipelineTest {
    private Pipeline<String, Set<String>> pipelineUsingCache;
    private Pipeline<String, Set<String>> pipelineUsingStart;
    private Stage<String, String> uppercaseStage;
    private Stage<String, Set<String>> splitStage;

    @BeforeEach
    void setUp() {
        uppercaseStage = mock();
        splitStage = mock();
        when(uppercaseStage.execute("abc")).thenReturn("ABC");
        when(uppercaseStage.execute("d e\nf")).thenReturn("D E\nF");

        when(splitStage.execute("ABC")).thenReturn(Set.of("ABC"));
        when(splitStage.execute("D E\nF")).thenReturn(Set.of("D", "E", "F"));

        Cache cache = new Cache();
        cache.cacheValue("abc", Set.of("ABC"));
        cache.cacheValue("d e\nf", Set.of("D", "E", "F"));
        pipelineUsingCache = new Pipeline<>(List.of(uppercaseStage, splitStage), cache);
        pipelineUsingStart = Pipeline.start(uppercaseStage).addStage(splitStage);
    }

    @Test
    void testStartWithNullStage() {
        assertThrows(IllegalArgumentException.class, () -> Pipeline.start(null));
    }

    @Test
    void testExecute(){
        assertEquals(Set.of("ABC"), pipelineUsingCache.execute("abc"));
        assertEquals(Set.of("D", "E", "F"), pipelineUsingCache.execute("d e\nf"));

        assertEquals(Set.of("ABC"), pipelineUsingStart.execute("abc"));
        assertEquals(Set.of("D", "E", "F"), pipelineUsingStart.execute("d e\nf"));
    }
}