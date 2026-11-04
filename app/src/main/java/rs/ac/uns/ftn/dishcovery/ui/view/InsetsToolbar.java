package rs.ac.uns.ftn.dishcovery.ui.view;

import android.content.Context;
import android.util.AttributeSet;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.appbar.MaterialToolbar;

public class InsetsToolbar extends MaterialToolbar {

    public InsetsToolbar(Context context) {
        super(context);
        init();
    }

    public InsetsToolbar(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public InsetsToolbar(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        final int left = getPaddingLeft();
        final int top = getPaddingTop();
        final int right = getPaddingRight();
        final int bottom = getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(this, (v, windowInsets) -> {
            Insets bars = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(left + bars.left, top + bars.top, right + bars.right, bottom);
            return windowInsets;
        });
    }
}