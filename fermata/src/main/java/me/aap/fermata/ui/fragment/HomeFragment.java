package me.aap.fermata.ui.fragment;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import me.aap.fermata.FermataApplication;
import me.aap.fermata.R;
import me.aap.fermata.addon.AddonManager;
import me.aap.fermata.media.lib.MediaLib.BrowsableItem;
import me.aap.fermata.media.lib.MediaLib.PlayableItem;
import me.aap.fermata.media.lib.SearchFolder;
import me.aap.fermata.media.service.FermataServiceUiBinder;
import me.aap.fermata.ui.activity.FermataActivity;
import me.aap.fermata.ui.activity.MainActivityDelegate;
import me.aap.fermata.ui.activity.VoiceCommand;
import me.aap.fermata.ui.view.HomeView;
import me.aap.utils.ui.UiUtils;
import me.aap.utils.ui.view.ToolBarView;

/** Source shortcuts and playback handoff. Only the chosen provider receives a search. */
public final class HomeFragment extends MainActivityFragment implements FermataServiceUiBinder.Listener {
	private int generation;
	private String lastQuery = "";

	@Override
	public int getFragmentId() {
		return R.id.home_fragment;
	}

	@Override
	public ToolBarView.Mediator getToolBarMediator() {
		return ToolBarView.Mediator.Invisible.instance;
	}

	@NonNull
	@Override
	public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup parent,
			@Nullable Bundle state) {
		HomeView home = new HomeView(requireContext(), v -> query(), v -> startVoiceAssistant(),
				v -> open(R.id.settings_fragment));
		AddonManager addons = AddonManager.get();
		boolean stremio = addons.hasAddon(R.id.stremio_fragment);
		if (addons.hasAddon(R.id.youtube_fragment))
			home.addSource(R.drawable.home_youtube, R.string.addon_name_youtube, 0xFFFF6C76,
					v -> open(R.id.youtube_fragment));
		if (stremio)
			home.addSource(R.drawable.home_stremio, R.string.addon_name_stremio, 0xFFBE9AFF,
					v -> open(R.id.stremio_fragment));
		if (addons.hasAddon(R.id.tv_fragment))
			home.addSource(R.drawable.home_live_tv, R.string.addon_name_tv, 0xFF4AE8C6,
					v -> open(R.id.tv_fragment));
		if (addons.hasAddon(R.id.web_browser_fragment))
			home.addSource(R.drawable.home_garden, R.string.tv_garden, 0xFFFFBD66,
					v -> openTvGarden(getActivityDelegate()));
		home.addSource(R.drawable.home_mirror, R.string.home_mirror, 0xFF68B6FF, v -> mirrorPhone());
		if (stremio) {
			home.addLibrary(R.drawable.timer, R.string.home_continue, v -> stremioFolder("stremiow:"));
			home.addLibrary(R.drawable.super_download, R.string.home_downloads, v -> stremioFolder("stremiodl:"));
		}
		home.addLibrary(R.drawable.favorite_filled, R.string.favorites, v -> open(R.id.favorites_fragment));
		home.addLibrary(me.aap.utils.R.drawable.folder, R.string.folders, v -> open(R.id.folders_fragment));
		return home;
	}

	private FermataActivity mirrorTarget() {
		MainActivityDelegate a = getActivityDelegate();
		if (a.getAppActivity().isCarActivity()) return a.getAppActivity();
		var assistant = a.getMediaSessionCallback().getAssistant();
		if ((assistant instanceof MainActivityDelegate car) && car.getAppActivity().isCarActivity() &&
				(car.getActiveFragment() != null) && car.getActiveFragment().isResumed()) {
			return car.getAppActivity();
		}
		return a.getAppActivity();
	}

	private void mirrorPhone() {
		if (FermataApplication.get().isMirroringMode()) {
			UiUtils.showAlert(requireContext(), R.string.home_mirror_active);
			return;
		}
		FermataActivity target = mirrorTarget();
		boolean car = target.isCarActivity();
		getActivityDelegate().createDialogBuilder().setTitle(R.string.home_mirror)
				.setMessage(car ? R.string.home_mirror_car : R.string.home_mirror_phone)
				.setNegativeButton(android.R.string.cancel, null)
				.setPositiveButton(car ? R.string.home_open_mirror : R.string.home_open_cast, (d, w) -> {
					if (!active()) return;
					if (target != mirrorTarget()) {
						UiUtils.showAlert(requireContext(), R.string.home_mirror_changed);
						return;
					}
					try {
						target.openPhoneMirror();
					} catch (RuntimeException unavailable) {
						UiUtils.showAlert(requireContext(), car ? R.string.home_mirror_unavailable :
								R.string.home_cast_unavailable);
					}
				}).show();
	}

	public static void openTvGarden(MainActivityDelegate a) {
		if (AddonManager.get().hasAddon(R.id.web_browser_fragment))
			a.showFragment(R.id.web_browser_fragment, "https://tv.garden/");
		else UiUtils.showAlert(a.getContext(), R.string.home_unavailable);
	}

	private void stremioFolder(String id) {
		MainActivityDelegate a = getActivityDelegate();
		a.getLib().getItem(id).main().onCompletion((item, err) -> {
			if (!active()) return;
			if (!(item instanceof BrowsableItem folder)) {
				UiUtils.showAlert(requireContext(), R.string.home_unavailable);
				return;
			}
			var children = folder.getChildren().main();
			a.setContentLoading(children);
			children.onCompletion((list, failure) -> {
				if (!active()) return;
				if (failure != null) UiUtils.showAlert(requireContext(), R.string.home_unavailable);
				else if (list.isEmpty()) UiUtils.showAlert(requireContext(),
						"stremiow:".equals(id) ? R.string.home_no_progress : R.string.home_no_downloads);
				else a.goToItem(folder);
			});
		});
	}

	private void open(int id) {
		if (((id == R.id.tv_fragment) || (id == R.id.stremio_fragment) || (id == R.id.youtube_fragment))
				&& !AddonManager.get().hasAddon(id)) {
			UiUtils.showAlert(requireContext(), R.string.home_unavailable);
			return;
		}
		getActivityDelegate().showFragment(id);
	}

	@Override
	public void onStart() {
		super.onStart();
		getActivityDelegate().getMediaServiceBinder().addBroadcastListener(this);
	}

	@Override
	public void onStop() {
		getActivityDelegate().getMediaServiceBinder().removeBroadcastListener(this);
		super.onStop();
	}

	@Override
	public void onPlayableChanged(PlayableItem oldItem, PlayableItem newItem) {
		updateRecent();
	}

	@Override
	public void onResume() {
		super.onResume();
		if (!isHidden()) updateRecent();
	}

	@Override
	public void onHiddenChanged(boolean hidden) {
		super.onHiddenChanged(hidden);
		if (!hidden && isResumed()) updateRecent();
	}

	@Override
	public void navBarItemReselected(int itemId) {
		if (getView() != null) getView().scrollTo(0, 0);
		updateRecent();
	}

	private boolean active() {
		return isResumed() && !isHidden() && (getView() != null);
	}

	private void updateRecent() {
		if (!active()) return;
		int request = ++generation;
		HomeView home = (HomeView) requireView();
		home.clearRecent();
		MainActivityDelegate a = getActivityDelegate();
		PlayableItem current = a.getMediaServiceBinder().getCurrentItem();
		if (current != null) {
			bindRecent(home, current, request);
		} else if (a.hasCurrent()) {
			a.getLib().getLastPlayedItem().main().onSuccess(item -> {
				if ((item != null) && active() && (request == generation)) bindRecent(home, item, request);
			});
		}
	}

	private void bindRecent(HomeView home, PlayableItem item, int request) {
		MainActivityDelegate a = getActivityDelegate();
		var binder = a.getMediaServiceBinder();
		boolean playing = item.equals(binder.getCurrentItem()) && binder.isPlaying();
		long position = playing || item.isExternal() ? 0 : a.getLib().getLastPlayedPosition(item);
		String state = getString(playing ? R.string.home_open : R.string.home_recent);
		String detail = position < 1000 ? state : state + "   ·   " +
				android.text.format.DateUtils.formatElapsedTime(position / 1000);
		View.OnClickListener open = v -> {
			if (!a.goToItem(item)) {
				UiUtils.showAlert(requireContext(), R.string.home_unavailable);
			} else if (!item.isExternal() && !(item.equals(binder.getCurrentItem()) && binder.isPlaying())) {
				a.getBody().playItem(item);
			}
		};
		home.showRecent(item.getName(), detail, open);
		item.getMediaItemDescription().main().onSuccess(md -> {
			if (!active() || (request != generation) || (md == null)) return;
			ImageView art = home.showRecent(TextUtils.isEmpty(md.getTitle()) ? item.getName() :
					md.getTitle(), detail, open);
			if (md.getIconBitmap() != null) {
				art.clearColorFilter();
				art.setImageBitmap(md.getIconBitmap());
			}
		});
	}

	private void query() {
		UiUtils.queryText(requireContext(), R.string.home_search, R.drawable.search, lastQuery)
				.onSuccess(this::chooseProvider);
	}

	@Override
	public boolean startVoiceAssistant() {
		getActivityDelegate().startSpeechRecognizer().onSuccess(words -> {
			if ((words != null) && !words.isEmpty()) chooseProvider(words.get(0));
		});
		return true;
	}

	private void chooseProvider(String text) {
		if (!active() || (text == null) || text.trim().isEmpty()) return;
		String q = lastQuery = text.trim();
		MainActivityDelegate a = getActivityDelegate();
		AddonManager addons = AddonManager.get();
		a.getContextMenu().show(b -> {
			b.setTitle(getString(R.string.home_results, q));
			if (addons.hasAddon(R.id.youtube_fragment))
				b.addItem(R.id.youtube_fragment, R.drawable.youtube, R.string.addon_name_youtube);
			if (addons.hasAddon(R.id.stremio_fragment))
				b.addItem(R.id.stremio_fragment, R.drawable.stremio, R.string.addon_name_stremio);
			b.addItem(R.id.folders_fragment, me.aap.utils.R.drawable.folder, R.string.folders);
			b.setSelectionHandler(item -> {
				int id = item.getItemId();
				if (id == R.id.folders_fragment) {
					var result = SearchFolder.search(q, ignored -> a.getLib().getFolders()).main();
					a.setContentLoading(result);
					result.onCompletion((folder, err) -> {
						if (!active()) return;
						if (err != null) UiUtils.showAlert(requireContext(), R.string.home_unavailable);
						else if ((folder == null) || folder.getItemsFound().isEmpty())
							UiUtils.showAlert(requireContext(), R.string.home_empty);
						else a.goToItem(folder);
					});
				} else if (addons.hasAddon(id) && (a.showFragment(id) instanceof MainActivityFragment f)) {
					f.voiceCommand(new VoiceCommand(q, VoiceCommand.ACTION_FIND));
				}
				return true;
			});
		});
	}
}
