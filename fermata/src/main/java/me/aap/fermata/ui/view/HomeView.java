package me.aap.fermata.ui.view;

import static android.view.ViewGroup.LayoutParams.MATCH_PARENT;
import static android.view.ViewGroup.LayoutParams.WRAP_CONTENT;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.text.Layout;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.core.graphics.ColorUtils;

import com.google.android.material.color.MaterialColors;

import me.aap.fermata.R;

/** Home uses the available pane width, which can differ from the device configuration. */
public final class HomeView extends ScrollView {
	private final int surface = MaterialColors.getColor(this, com.google.android.material.R.attr.colorSecondary);
	private final int ink = MaterialColors.getColor(this, android.R.attr.textColorSecondary);
	private final int accent = ColorUtils.calculateLuminance(surface) > 0.6 ? 0xFF155772 :
			MaterialColors.getColor(this, com.google.android.material.R.attr.colorOnSecondary);
	private final LinearLayout content = row(false);
	private final LinearLayout header = row(true);
	private final LinearLayout resume = row(true);
	private final TextView brand = label(R.string.home_brand, 20);
	private final LinearLayout searchButton = row(true);
	private final TextView searchHint = label(R.string.home_search, 15);
	private final GridLayout sources = new GridLayout(getContext());
	private final GridLayout library = new GridLayout(getContext());
	private final TextView title = label(0, 17);
	private final TextView status = label(0, 13);
	private final ImageView art = icon(R.drawable.play, accent);
	private final TextView explore = label(R.string.home_sources, 14);
	private int paneWidth;

	public HomeView(Context context, OnClickListener search, OnClickListener mic, OnClickListener settings) {
		super(context);
		setFillViewport(true);
		addView(content, new LayoutParams(MATCH_PARENT, WRAP_CONTENT));
		content.setPadding(dp(10), dp(6), dp(10), dp(68));
		content.addView(header);
		ImageView mark = icon(R.drawable.super_mark, 0);
		if (ColorUtils.calculateLuminance(surface) > 0.6) {
			// Keep the white play mark visible on light backgrounds.
			mark.setBackground(panel(0xFF101D31, 0));
			LinearLayout.LayoutParams logo = new LinearLayout.LayoutParams(dp(42), dp(42));
			logo.setMargins(dp(3), 0, dp(3), 0);
			header.addView(mark, logo);
		} else {
			header.addView(mark, dp(48), dp(48));
		}
		header.addView(brand, new LinearLayout.LayoutParams(0, WRAP_CONTENT, 1));
		header.setPaddingRelative(0, 0, dp(4), dp(6));
		searchButton.setPadding(dp(12), 0, dp(12), 0);
		searchButton.addView(icon(R.drawable.search, accent), dp(24), dp(24));
		searchHint.setPaddingRelative(dp(8), 0, dp(12), 0);
		searchButton.addView(searchHint);
		button(searchButton, R.string.home_search, accent, search);
		header.addView(searchButton, WRAP_CONTENT, dp(48));
		header.addView(action(R.drawable.home_mic, R.string.voice_search, mic));
		header.addView(action(R.drawable.settings, R.string.settings, settings));

		LinearLayout.LayoutParams recent = new LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT);
		recent.setMargins(dp(4), dp(4), dp(4), 0);
		content.addView(resume, recent);
		resume.setVisibility(GONE);
		resume.setPadding(dp(12), dp(10), dp(14), dp(10));
		resume.addView(art, dp(50), dp(50));
		LinearLayout info = row(false);
		info.setPadding(dp(12), 0, dp(8), 0);
		status.setTextColor(accent);
		info.addView(status);
		title.setBreakStrategy(Layout.BREAK_STRATEGY_BALANCED);
		info.addView(title);
		resume.addView(info, new LinearLayout.LayoutParams(0, WRAP_CONTENT, 1));
		ImageView play = icon(R.drawable.play, 0);
		play.setColorFilter(surface);
		GradientDrawable circle = new GradientDrawable();
		circle.setShape(GradientDrawable.OVAL);
		circle.setColor(accent);
		play.setBackground(circle);
		play.setPadding(dp(7), dp(7), dp(5), dp(7));
		resume.addView(play, dp(36), dp(36));
		section(explore, sources);
		section(label(R.string.home_library, 14), library);
	}

	public void addSource(int image, int text, int color, OnClickListener click) {
		LinearLayout tile = row(false);
		tile.setGravity(Gravity.CENTER);
		tile.addView(icon(image, 0), dp(52), dp(52));
		TextView name = label(text, 16);
		name.setGravity(Gravity.CENTER);
		name.setMaxLines(2);
		tile.addView(name, MATCH_PARENT, WRAP_CONTENT);
		// Preserve the logo colors. Give each card a wash of its own accent.
		GradientDrawable card = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{
				ColorUtils.blendARGB(surface, color, 0.30f),
				ColorUtils.blendARGB(surface, color, 0.08f)});
		card.setCornerRadius(dp(16));
		card.setStroke(dp(1), ColorUtils.blendARGB(surface, color, 0.38f));
		button(tile, text, ColorUtils.blendARGB(surface, color, 0.22f), click, card);
		sources.addView(tile);
	}

	public void addLibrary(int image, int text, OnClickListener click) {
		LinearLayout tile = row(true);
		tile.setPaddingRelative(dp(10), dp(8), dp(8), dp(8));
		tile.setMinimumHeight(dp(52));
		tile.addView(icon(image, accent), dp(24), dp(24));
		TextView name = label(text, 14);
		name.setPaddingRelative(dp(8), 0, 0, 0);
		name.setMaxLines(2);
		tile.addView(name, new LinearLayout.LayoutParams(0, WRAP_CONTENT, 1));
		button(tile, text, 0, click);
		library.addView(tile);
	}

	public ImageView showRecent(CharSequence name, CharSequence detail, OnClickListener click) {
		title.setText(name);
		status.setText(detail);
		art.setImageResource(R.drawable.video);
		art.setColorFilter(accent);
		int highlight = ColorUtils.blendARGB(surface, accent, 0.22f);
		GradientDrawable backdrop = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
				new int[]{highlight, ColorUtils.blendARGB(surface, accent, 0.06f)});
		backdrop.setCornerRadius(dp(14));
		button(resume, 0, highlight, click, backdrop);
		resume.setContentDescription(detail + ", " + name);
		resume.setVisibility(VISIBLE);
		return art;
	}

	public void clearRecent() {
		resume.setVisibility(GONE);
		resume.setOnClickListener(null);
		art.setImageDrawable(null);
	}

	private void section(TextView heading, GridLayout grid) {
		heading.setTextColor(accent);
		heading.setPaddingRelative(dp(6), dp(10), 0, dp(2));
		content.addView(heading);
		content.addView(grid);
	}

	@Override
	protected void onMeasure(int width, int height) {
		int available = MeasureSpec.getSize(width);
		if (paneWidth != available) {
			paneWidth = available;
			float scale = Math.max(1, getResources().getConfiguration().fontScale);
			boolean wide = available >= dp((int) (510 * scale));
			searchHint.setVisibility(wide ? VISIBLE : GONE);
			title.setMaxLines(wide ? 1 : 2);
			brand.setTextSize(wide ? 20 : 16);
			brand.setVisibility(available >= dp((int) (228 + 112 * scale)) ? VISIBLE : GONE);
			header.setGravity(Gravity.CENTER_VERTICAL | (brand.getVisibility() == GONE ? Gravity.CENTER_HORIZONTAL : Gravity.START));
			int space = Math.max(0, available - dp(20));
			int columns = space >= dp((int) (480 * scale)) ? 4 : space >= dp(218) ? 2 : 1;
			if ((sources.getChildCount() == 5) && (space >= dp((int) (590 * scale)))) columns = 5;
			arrange(sources, columns);
			arrange(library, space >= dp((int) (620 * scale)) ? 4 :
					space >= dp((int) (286 * scale)) ? 2 : 1);
		}
		super.onMeasure(width, height);
	}

	private void arrange(GridLayout grid, int columns) {
		int count = grid.getChildCount();
		if (count == 0) {
			if (grid == sources) explore.setVisibility(GONE);
			return;
		}
		columns = Math.min(columns, count);
		// Reset before a rotation so previous column spans cannot exceed the new width.
		grid.setColumnCount(GridLayout.UNDEFINED);
		for (int i = 0; i < count; i++) {
			int span = i == count - 1 ? columns - i % columns : 1;
			if (grid == sources) {
				// A lone final source fills a compact row on narrow screens.
				LinearLayout tile = (LinearLayout) grid.getChildAt(i);
				boolean compact = span > 1;
				tile.setOrientation(compact ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
				int inset = dp(compact ? 6 : 12);
				tile.setPadding(dp(4), inset, dp(4), dp(compact ? 6 : 14));
				TextView name = (TextView) tile.getChildAt(1);
				name.setPaddingRelative(compact ? dp(10) : 0, compact ? 0 : dp(5), 0, 0);
				name.getLayoutParams().width = compact ? WRAP_CONTENT : MATCH_PARENT;
			}
			GridLayout.LayoutParams lp = new GridLayout.LayoutParams(
					GridLayout.spec(i / columns, GridLayout.FILL),
					GridLayout.spec(i % columns, span, GridLayout.FILL, (float) span));
			lp.width = 0;
			lp.setMargins(dp(4), dp(4), dp(4), dp(4));
			grid.getChildAt(i).setLayoutParams(lp);
		}
		grid.setColumnCount(columns);
	}

	private View action(int image, int text, OnClickListener click) {
		ImageView v = icon(image, ink);
		LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(48), dp(48));
		params.setMarginStart(dp(6));
		v.setLayoutParams(params);
		v.setPadding(dp(12), dp(12), dp(12), dp(12));
		button(v, text, 0, click);
		return v;
	}

	private void button(View v, int text, int tint, OnClickListener click) {
		int fill = ColorUtils.blendARGB(surface, tint == 0 ? ink : tint, tint == 0 ? 0.04f : 0.14f);
		button(v, text, fill, click, panel(fill, 0));
	}

	private void button(View v, int text, int fill, OnClickListener click, GradientDrawable normal) {
		v.setBackground(buttonBackground(normal, fill));
		v.setFocusable(true);
		if (text != 0) v.setContentDescription(getContext().getString(text));
		v.setOnClickListener(click);
	}

	private StateListDrawable buttonBackground(GradientDrawable normal, int fill) {
		StateListDrawable bg = new StateListDrawable();
		bg.addState(new int[]{android.R.attr.state_pressed}, panel(ColorUtils.blendARGB(fill, ink, 0.22f), accent));
		bg.addState(new int[]{android.R.attr.state_focused}, panel(fill, accent));
		bg.addState(new int[0], normal);
		return bg;
	}

	private GradientDrawable panel(int fill, int stroke) {
		GradientDrawable bg = new GradientDrawable();
		bg.setColor(fill);
		bg.setCornerRadius(dp(14));
		if (stroke != 0) bg.setStroke(dp(2), stroke);
		return bg;
	}

	private ImageView icon(int image, int color) {
		ImageView v = new ImageView(getContext());
		v.setImageResource(image);
		if (color != 0) {
			if (ColorUtils.calculateLuminance(surface) > 0.6)
				color = ColorUtils.blendARGB(color, 0xFF000000, 0.5f);
			v.setColorFilter(color);
		}
		return v;
	}

	private TextView label(int text, int size) {
		TextView v = new TextView(getContext());
		v.setTextColor(ink);
		v.setTextSize(size);
		v.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
		v.setMaxLines(1);
		v.setEllipsize(TextUtils.TruncateAt.END);
		if (text != 0) v.setText(text);
		return v;
	}

	private LinearLayout row(boolean horizontal) {
		LinearLayout v = new LinearLayout(getContext());
		v.setOrientation(horizontal ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
		if (horizontal) v.setGravity(Gravity.CENTER_VERTICAL);
		return v;
	}

	private int dp(int value) {
		return Math.round(value * getResources().getDisplayMetrics().density);
	}
}
