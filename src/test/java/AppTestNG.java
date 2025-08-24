import org.testng.Assert;
import org.testng.annotations.Test;

public class AppTestNG {
    @Test
    public void testHelloWorld() {
        Assert.assertEquals(1 + 1, 2);
    }
}