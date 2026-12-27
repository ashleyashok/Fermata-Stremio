package me.aap.fermata.addon.stremio;

import static java.util.Objects.requireNonNull;
import static me.aap.utils.function.ResultConsumer.Cancel.isCancellation;

import android.content.Context;
import android.text.InputType;
import android.widget.EditText;
import android.widget.LinearLayout;

import me.aap.fermata.addon.AddonManager;
import me.aap.fermata.media.lib.DefaultMediaLib;
import me.aap.fermata.media.lib.MediaLib.Item;
import me.aap.fermata.media.service.FermataServiceUiBinder;
import me.aap.fermata.ui.activity.VoiceCommand;
import me.aap.fermata.ui.fragment.MediaLibFragment;
import me.aap.fermata.ui.fragment.ToolBarMediator;
import me.aap.fermata.ui.view.MediaItemMenuHandler;
import me.aap.utils.app.App;
import me.aap.utils.async.FutureSupplier;
import me.aap.utils.async.Promise;
import me.aap.utils.log.Log;
import me.aap.utils.ui.UiUtils;
import me.aap.utils.ui.activity.ActivityDelegate;
import me.aap.utils.ui.fragment.ActivityFragment;
import me.aap.utils.ui.menu.OverlayMenu;
import me.aap.utils.ui.menu.OverlayMenuItem;
import me.aap.utils.ui.view.FloatingButton;
import me.aap.utils.ui.view.ToolBarView;

/**
 * The Stremio screen: browse add-ons/catalogs, plus a menu for search, sign-in and add-on sync.
 */
public class StremioFragment extends MediaLibFragment {
	private static final ToolBarMediator TOOLBAR = new ToolBarMediator() {
		@Override
		protected void addFragmentTools(ToolBarView bar, ActivityFragment fragment) {
			addButton(bar, me.aap.fermata.R.drawable.search,
					v -> ((StremioFragment) fragment).searchCatalogs(), R.id.stremio_menu_search)
					.setContentDescription(bar.getContext().getString(R.string.stremio_search_catalogs));
		}
	};

	@Override
	public ToolBarView.Mediator getToolBarMediator() {
		return TOOLBAR;
	}

	@Override
	protected ListAdapter createAdapter(FermataServiceUiBinder b) {
		return new ListAdapter(getMainActivity(), getRootItem());
	}

	@Override
	public CharSequence getFragmentTitle() {
		return getResources().getString(me.aap.fermata.R.string.addon_name_stremio);
	}

	@Override
	public int getFragmentId() {
		return me.aap.fermata.R.id.stremio_fragment;
	}

	@Override
	public FloatingButton.Mediator getFloatingButtonMediator() {
		return StremioFloatingButtonMediator.instance;
	}

	public void navBarItemReselected(int itemId) {
		getAdapter().setParent(getRootItem());
	}

	public StremioRootItem getRootItem() {
		return requireNonNull(AddonManager.get().getAddon(StremioAddon.class)).getRootItem(
				(DefaultMediaLib) getMainActivity().getLib());
	}

	@Override
	protected boolean isSupportedItem(Item i) {
		return i instanceof StremioItem;
	}

	@Override
	protected boolean isRefreshSupported() {
		return true;
	}

	// ---- Menus ----

	void showStremioMenu() {
		StremioRootItem root = getRootItem();
		getMainActivity().getContextMenu().show(b -> {
			b.setTitle(me.aap.fermata.R.string.addon_name_stremio);
			b.setSelectionHandler(this::menuItemSelected);
			b.addItem(R.id.stremio_menu_search, me.aap.fermata.R.drawable.search, R.string.stremio_search);
			if (root.isSignedIn()) {
				b.addItem(R.id.stremio_menu_sync, me.aap.fermata.R.drawable.refresh, R.string.stremio_sync);
				b.addItem(R.id.stremio_menu_sign_out, me.aap.fermata.R.drawable.stremio,
						R.string.stremio_sign_out);
			} else {
				b.addItem(R.id.stremio_menu_sign_in, me.aap.fermata.R.drawable.stremio,
						R.string.stremio_sign_in);
				b.addItem(R.id.stremio_menu_sign_in_key, me.aap.fermata.R.drawable.stremio,
						R.string.stremio_sign_in_key);
			}
			b.addItem(R.id.stremio_menu_add_addon, me.aap.fermata.R.drawable.add_folder,
					R.string.stremio_add_addon);
			b.addItem(R.id.stremio_menu_auto_subtitles, checkIcon(root.isAutoSubtitles()),
					R.string.stremio_auto_subtitles);
			b.addItem(R.id.stremio_menu_wifi_only, checkIcon(DownloadManager.get().isWifiOnly()),
					R.string.stremio_wifi_only);
		});
	}

	private static int checkIcon(boolean checked) {
		return checked ? me.aap.utils.R.drawable.check_box : me.aap.utils.R.drawable.check_box_blank;
	}

	private void searchCatalogs() {
		UiUtils.queryText(requireContext(), R.string.stremio_search_catalogs, me.aap.fermata.R.drawable.search)
				.onSuccess(this::searchCatalogs);
	}

	@Override
	public void voiceCommand(VoiceCommand cmd) {
		if (cmd.isFind()) searchCatalogs(cmd.getQuery());
		else super.voiceCommand(cmd);
	}

	private void searchCatalogs(String q) {
		if ((q == null) || q.trim().isEmpty() || !isResumed() || isHidden()) return;
		ToolBarView bar = getMainActivity().getToolBar();
		if ((bar.getMediator() == TOOLBAR) && bar.getFilter().isShown())
			TOOLBAR.setFilterVisibility(bar, false);
		StremioRootItem root = getRootItem();
		// First launch may still be installing the default catalog.
		if (!root.getAddons().isEmpty()) {
			getAdapter().setParent(SearchItem.get(root, q.trim()));
			return;
		}
		root.getChildren().main().onSuccess(items -> {
			if (!isResumed() || isHidden()) return;
			if (root.getAddons().isEmpty()) UiUtils.showAlert(requireContext(), R.string.no_catalog);
			else getAdapter().setParent(SearchItem.get(root, q.trim()));
		});
	}

	private boolean menuItemSelected(OverlayMenuItem item) {
		int id = item.getItemId();
		StremioRootItem root = getRootItem();
		Context ctx = getContext();

		if (id == R.id.stremio_menu_search) {
			searchCatalogs();
		} else if (id == R.id.stremio_menu_sign_in) {
			queryLogin().onSuccess(c -> report(root.signIn(c[0], c[1])));
		} else if (id == R.id.stremio_menu_sign_in_key) {
			UiUtils.queryText(ctx, R.string.stremio_auth_key, me.aap.fermata.R.drawable.stremio)
					.onSuccess(k -> {
						if ((k != null) && !k.trim().isEmpty()) report(root.signInWithKey(k));
					});
		} else if (id == R.id.stremio_menu_sync) {
			report(root.sync());
		} else if (id == R.id.stremio_menu_sign_out) {
			root.signOut();
			getAdapter().setParent(root);
		} else if (id == R.id.stremio_menu_auto_subtitles) {
			root.setAutoSubtitles(!root.isAutoSubtitles());
		} else if (id == R.id.stremio_menu_wifi_only) {
			DownloadManager dm = DownloadManager.get();
			dm.setWifiOnly(!dm.isWifiOnly());
		} else if (id == R.id.stremio_menu_add_addon) {
			UiUtils.queryText(ctx, R.string.stremio_addon_url, me.aap.fermata.R.drawable.add_folder)
					.onSuccess(u -> {
						if ((u == null) || u.trim().isEmpty()) return;
						root.addAddon(u).main().onCompletion((v, err) -> {
							if (err != null) showError(err);
							getAdapter().setParent(root);
						});
					});
		}
		return true;
	}

	private int playRequest;

	private void smartPlay(StremioBrowsable video) {
		int request = ++playRequest;
		var parent = getAdapter().getParent();
		var streams = video.getChildren().main();
		getMainActivity().setContentLoading(streams);
		streams.onCompletion((items, failure) -> {
			if ((request != playRequest) || !isResumed() || isHidden() ||
					(parent != getAdapter().getParent()) || isCancellation(failure)) return;
			StreamItem best = null;
			int score = Integer.MIN_VALUE;
			if (items != null) {
				for (Item i : items) {
					if (!(i instanceof StreamItem s) || s.isTorrent()) continue;
					int rank = StreamRank.score(s.stream.optString("name") + " " + StreamItem.title(s.stream));
					if (rank > score) {
						best = s;
						score = rank;
					}
				}
			}
			if (best != null) getMainActivity().getBody().playItem(best);
			else {
				getAdapter().setParent(video);
				UiUtils.showAlert(requireContext(), R.string.smart_play_manual);
			}
		});
	}

	@Override
	public void switchingTo(@androidx.annotation.NonNull ActivityFragment next) {
		playRequest++;
		super.switchingTo(next);
	}

	@Override
	public void contributeToContextMenu(OverlayMenu.Builder b, MediaItemMenuHandler h) {
		Item i = h.getItem();
		if ((i instanceof EpisodeItem) || (i instanceof VideoItem) ||
				((i instanceof MetaItem m) && "movie".equals(m.type))) {
			b.addItem(R.id.stremio_smart_play, me.aap.fermata.R.drawable.play, R.string.smart_play)
					.setHandler(entry -> {
						smartPlay((StremioBrowsable) i);
						return true;
					});
		}
		if (i instanceof AddonItem) {
			b.addItem(R.id.stremio_menu_remove_addon, me.aap.fermata.R.drawable.delete,
							me.aap.fermata.R.string.delete).setData(i)
					.setHandler(this::contextMenuItemSelected);
		} else if ((i instanceof StreamItem) && ((StreamItem) i).video.isSeekable()) {
			b.addItem(R.id.stremio_menu_download, R.drawable.stremio_download, R.string.stremio_download)
					.setData(i).setHandler(this::contextMenuItemSelected);
		} else if (i instanceof DownloadedItem) {
			b.addItem(R.id.stremio_menu_delete_download, me.aap.fermata.R.drawable.delete,
					R.string.stremio_delete_download).setData(i).setHandler(this::contextMenuItemSelected);
		} else if (i instanceof PendingDownloadItem) {
			DownloadManager.Download d = DownloadManager.get().find(((PendingDownloadItem) i).key);
			if ((d != null) && (d.state == DownloadManager.State.FAILED)) {
				b.addItem(R.id.stremio_menu_retry_download, me.aap.fermata.R.drawable.refresh,
						R.string.stremio_retry_download).setData(i).setHandler(this::contextMenuItemSelected);
			}
			b.addItem(R.id.stremio_menu_cancel_download, me.aap.fermata.R.drawable.delete,
					R.string.stremio_cancel_download).setData(i).setHandler(this::contextMenuItemSelected);
		}
		super.contributeToContextMenu(b, h);
	}

	private boolean contextMenuItemSelected(OverlayMenuItem item) {
		int id = item.getItemId();
		StremioRootItem root = getRootItem();
		if (id == R.id.stremio_menu_remove_addon) {
			AddonItem a = item.getData();
			root.removeAddon(a.addon.getId());
			getAdapter().setParent(root);
		} else if (id == R.id.stremio_menu_download) {
			StreamItem s = item.getData();
			DownloadManager.get().enqueue(s);
			UiUtils.showInfo(getContext(), getString(R.string.stremio_download_added, s.getName()));
		} else if (id == R.id.stremio_menu_delete_download) {
			DownloadedItem d = item.getData();
			DownloadManager.get().remove(d.key);
		} else if (id == R.id.stremio_menu_cancel_download) {
			PendingDownloadItem d = item.getData();
			DownloadManager.get().remove(d.key);
		} else if (id == R.id.stremio_menu_retry_download) {
			PendingDownloadItem d = item.getData();
			DownloadManager.get().retry(d.key);
		}
		return true;
	}

	// ---- Sign-in ----

	/** Email + masked password dialog. The password is sent to Stremio once and never stored. */
	private FutureSupplier<String[]> queryLogin() {
		Promise<String[]> p = new Promise<>();
		Context ctx = getContext();
		ActivityDelegate a = ActivityDelegate.get(ctx);

		EditText email = a.createEditText(ctx);
		email.setSingleLine();
		email.setHint(R.string.stremio_email);
		email.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);

		EditText pass = a.createEditText(ctx);
		pass.setSingleLine();
		pass.setHint(R.string.stremio_password);
		pass.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);

		LinearLayout layout = new LinearLayout(ctx);
		layout.setOrientation(LinearLayout.VERTICAL);
		layout.addView(email);
		layout.addView(pass);

		a.createDialogBuilder(ctx)
				.setTitle(me.aap.fermata.R.drawable.stremio, R.string.stremio_sign_in)
				.setView(layout)
				.setNegativeButton(android.R.string.cancel, (d, i) -> p.cancel())
				.setPositiveButton(android.R.string.ok, (d, i) -> {
					String e = email.getText().toString().trim();
					String pw = pass.getText().toString();
					pass.setText("");
					if (e.isEmpty() || pw.isEmpty()) p.cancel();
					else p.complete(new String[]{e, pw});
				})
				.show();
		return p;
	}

	private void report(FutureSupplier<Integer> f) {
		StremioRootItem root = getRootItem();
		f.main().onCompletion((n, err) -> {
			if (err != null) {
				showError(err);
			} else {
				UiUtils.showAlert(getContext(), getString(R.string.stremio_signed_in, (n == null) ? 0 : n));
			}
			getAdapter().setParent(root);
		});
	}

	private void showError(Throwable err) {
		if (isCancellation(err)) return;
		Log.e(err, "Stremio request failed");
		String msg = err.getLocalizedMessage();
		App.get().getHandler().post(() -> UiUtils.showAlert(getContext(),
				getString(R.string.stremio_err, (msg != null) ? msg : err.toString())));
	}
}
