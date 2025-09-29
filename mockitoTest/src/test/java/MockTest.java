import java.io.IOException;
import java.util.function.Consumer;
import static org.mockito.ArgumentMatchers.assertArg;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.BDDMockito.then;
//import static org.apacje

import org.assertj.core.api.ThrowingConsumer;
import org.junit.jupiter.api.Test;

public class MockTest {

    @Test
    public void test() {
        assertArg( x -> {
            throw new RuntimeException();
        });

    }
}
