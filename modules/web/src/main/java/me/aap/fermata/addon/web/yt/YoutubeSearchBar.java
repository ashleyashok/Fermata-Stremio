package me.aap.fermata.addon.web.yt;

import static android.view.ViewGroup.LayoutParams.WRAP_CONTENT;
import static androidx.constraintlayout.widget.ConstraintLayout.LayoutParams.LEFT;

import android.view.KeyEvent;
import android.view.inputmethod.EditorInfo;

import com.google.android.material.color.MaterialColors;

import me.aap.fermata.addon.web.R;
import me.aap.utils.ui.UiUtils;
import me.aap.utils.ui.fragment.ActivityFragment;
import me.aap.utils.ui.view.ToolBarView;

/** Uses the host's CarEditText and keyboard, independent of the YouTube page's input handling. */
final class YoutubeSearchBar implements ToolBarView.Mediator {
	static final YoutubeSearchBar INSTANCE = new YoutubeSearchBar();

	@Override
	public void enable(ToolBarView bar, ActivityFragment fragment) {
		YoutubeFragment youtube = (YoutubeFragment) fragment;
		var input = createEditText(bar);
		input.setSingleLine();
		input.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
		input.setHint(R.string.youtube_search);
		input.setTextColor(MaterialColors.getColor(input, com.google.android.material.R.attr.colorOnPrimary));
		input.setBackgroundResource(R.drawable.youtube_search_field);
		int inset = (int) UiUtils.toPx(bar.getContext(), 12);
		input.setPaddingRelative(inset, input.getPaddingTop(), inset, input.getPaddingBottom());
		setLayoutParams(input, 0, WRAP_CONTENT).horizontalWeight = 2;
		addView(bar, input, R.id.youtube_query, LEFT);

		Runnable submit = () -> {
			String query = input.getText().toString().trim();
			if (query.isEmpty()) return;
			youtube.getActivityDelegate().getAppActivity().stopInput();
			input.clearFocus();
			input.setText("");
			youtube.search(query);
		};
		input.setOnKeyListener((v, key, event) -> {
			if ((key != KeyEvent.KEYCODE_ENTER) && (key != KeyEvent.KEYCODE_NUMPAD_ENTER)) {
				return UiUtils.dpadFocusHelper(v, key, event);
			}
			if ((event.getAction() == KeyEvent.ACTION_DOWN) && (event.getRepeatCount() == 0)) submit.run();
			return true;
		});
		addButton(bar, me.aap.fermata.R.drawable.search, v -> submit.run(), R.id.youtube_search)
				.setContentDescription(bar.getContext().getString(R.string.youtube_search));
		addButton(bar, me.aap.fermata.R.drawable.record_voice, v -> {
			youtube.getActivityDelegate().getAppActivity().stopInput();
			youtube.startYoutubeVoiceSearch();
		}, R.id.youtube_voice).setContentDescription(
				bar.getContext().getString(me.aap.fermata.R.string.voice_search));
		ToolBarView.Mediator.super.enable(bar, fragment);
	}
}
