package in.adityajyotish.phaladesh;

import android.webkit.JavascriptInterface;

public final class AndroidBridge {
    @JavascriptInterface
    public String calculate(String json) {
        return JyotishCalculator.calculate(json).toString();
    }
}
