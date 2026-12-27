package me.aap.fermata.ui.view;

import static android.view.View.MeasureSpec.EXACTLY;
import static android.view.View.MeasureSpec.makeMeasureSpec;
import static org.junit.Assert.*;

import android.app.Application;
import android.content.res.Configuration;
import android.view.ContextThemeWrapper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import java.util.concurrent.atomic.AtomicInteger;

import me.aap.fermata.R;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, application = Application.class, qualifiers = "mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class HomeViewTest {
	private final AtomicInteger clicks = new AtomicInteger();
	private final View.OnClickListener tap = v -> clicks.incrementAndGet();

	private HomeView home(float scale, int theme) {
		var app = RuntimeEnvironment.getApplication();
		Configuration config = new Configuration(app.getResources().getConfiguration());
		config.fontScale = scale;
		var context = new ContextThemeWrapper(app.createConfigurationContext(config), theme);
		HomeView h = new HomeView(context, tap, tap, tap);
		h.addLibrary(R.drawable.favorite_filled, R.string.favorites, tap);
		h.addLibrary(me.aap.utils.R.drawable.folder, R.string.folders, tap);
		return h;
	}

	@Test
	public void scalesAndReflowsAllControlsOnResize() {
		for (float scale : new float[]{1, 1.4f}) {
			HomeView h = home(scale, R.style.AppTheme_Dark);
			h.addSource(R.drawable.home_youtube, R.string.addon_name_youtube, 0xFFFF6C76, tap);
			h.addSource(R.drawable.home_stremio, R.string.addon_name_stremio, 0xFFBE9AFF, tap);
			h.addSource(R.drawable.home_live_tv, R.string.addon_name_tv, 0xFF4AE8C6, tap);
			h.addSource(R.drawable.home_garden, R.string.tv_garden, 0xFFFFBD66, tap);
			h.addSource(R.drawable.home_mirror, R.string.home_mirror, 0xFF68B6FF, tap);
			h.addLibrary(R.drawable.timer, R.string.home_continue, tap);
			h.addLibrary(R.drawable.super_download, R.string.home_downloads, tap);
			h.showRecent("A long film title with a long episode description", "Last played", tap);
			for (int width : new int[]{800, 360, 260, 570, 1024}) check(h, width, 13);
			h.clearRecent();
			check(h, 360, 12);
		}
	}

	@Test
	public void homeKeepsSourceArtworkInFullColor() {
		for (int theme : new int[]{R.style.AppTheme_Dark, R.style.AppTheme_Light}) {
			HomeView h = home(1, theme);
			h.addSource(R.drawable.home_youtube, R.string.addon_name_youtube, 0xFFFF6C76, tap);
			h.addSource(R.drawable.home_stremio, R.string.addon_name_stremio, 0xFFBE9AFF, tap);
			check(h, 360, 7);
			for (int id : new int[]{R.string.addon_name_youtube, R.string.addon_name_stremio}) {
				var matches = new java.util.ArrayList<View>();
				h.findViewsWithText(matches, h.getContext().getString(id), View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION);
				assertEquals(1, matches.size());
				ImageView icon = (ImageView) ((ViewGroup) matches.get(0)).getChildAt(0);
				assertNotNull(icon.getDrawable());
				assertNull(icon.getColorFilter());
				assertTrue(icon.getWidth() >= 48 && icon.getHeight() >= 48);
			}
		}
	}

	@Test
	public void oddNumberOfSourcesLeavesNoEmptyLastCell() {
		HomeView h = home(1, R.style.AppTheme_Classic);
		h.addSource(R.drawable.home_youtube, R.string.addon_name_youtube, 0xFFFF6C76, tap);
		h.addSource(R.drawable.home_live_tv, R.string.addon_name_tv, 0xFF4AE8C6, tap);
		h.addSource(R.drawable.home_garden, R.string.tv_garden, 0xFFFFBD66, tap);
		check(h, 320, 8);
		check(h, 800, 8);
	}

	@Test
	public void worksWhenOptionalSourcesAreDisabled() {
		for (int theme : new int[]{R.style.AppTheme_Classic, R.style.AppTheme_Light}) {
			HomeView h = home(1, theme);
			check(h, 360, 5);
		}
	}

	private void check(HomeView home, int width, int expectedClicks) {
		home.measure(makeMeasureSpec(width, EXACTLY), makeMeasureSpec(400, EXACTLY));
		home.layout(0, 0, width, 400);
		clicks.set(0);
		visit(home, width);
		assertEquals(expectedClicks, clicks.get());
	}

	private void visit(View child, int width) {
		if (child.getVisibility() != View.VISIBLE) return;
		if (child.isClickable()) {
			assertTrue(child.isFocusable());
			assertNotNull(child.getContentDescription());
			assertTrue(child.getWidth() >= 48 && child.getHeight() >= 48);
			assertTrue(child.getRight() <= width);
			assertTrue(child.performClick());
		}
		// Source and library buttons must fit. A long media title can end with an ellipsis.
		if (child instanceof TextView text && text.getMaxLines() > 1 && ((View) text.getParent()).isClickable()) {
			var layout = text.getLayout();
			assertEquals(text.getText().toString(), 0, layout.getEllipsisCount(layout.getLineCount() - 1));
		}
		if (child instanceof ViewGroup group) {
			for (int i = 0; i < group.getChildCount(); i++) visit(group.getChildAt(i), group.getWidth());
		}
	}
}
