package me.aap.fermata.addon.tv;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

import me.aap.fermata.addon.tv.m3u.TvM3uEpgItem;
import me.aap.fermata.addon.tv.m3u.TvM3uFile;
import me.aap.fermata.addon.tv.m3u.TvM3uFileSystem;
import me.aap.fermata.addon.tv.m3u.TvM3uFileSystemProvider;
import me.aap.fermata.addon.tv.m3u.TvM3uGroupItem;
import me.aap.fermata.addon.tv.m3u.TvM3uItem;
import me.aap.fermata.addon.tv.m3u.TvM3uTrackItem;
import me.aap.fermata.media.lib.DefaultMediaLib;
import me.aap.fermata.media.lib.ItemContainer;
import me.aap.fermata.media.lib.MediaLib;
import me.aap.fermata.media.lib.MediaLib.Item;
import me.aap.utils.async.FutureSupplier;
import me.aap.utils.function.IntSupplier;
import me.aap.utils.function.Supplier;
import me.aap.utils.pref.PreferenceStore;

import static me.aap.utils.async.Completed.completed;
import static me.aap.utils.collection.CollectionUtils.contains;

/**
 * @author Andrey Pavlenko
 */
public class TvRootItem extends ItemContainer<TvM3uItem> implements TvItem {
	public static final String ID = "TV";
	private static final Pref<IntSupplier> SOURCE_COUNTER = Pref.i("SOURCE_COUNTER", 0).withInheritance(false);
	private static final Pref<Supplier<int[]>> SOURCE_IDS = Pref.ia("SOURCE_IDS", () -> new int[0]).withInheritance(false);
	private final DefaultMediaLib lib;

	// User sources are numbered from 1. Zero is stable across restarts and is never saved
	// to the user's source list, even after adding or moving a custom playlist.
	private TvM3uItem freeTv() {
		TvM3uFileSystem fs = TvM3uFileSystem.getInstance();
		TvM3uFile file = new TvM3uFile(fs.toRid("0"));
		if (!FreeTv.URL.equals(file.getUrl())) {
			file.setName("Free IPTV · IPTV-org");
			file.setVideo(true);
			file.setMaxAge(TvM3uFile.M3U_FILE_AGE);
			file.setUrl(FreeTv.URL);
		}
		return TvM3uItem.create(this, file, 0);
	}

	public TvRootItem(DefaultMediaLib lib) {
		super(ID, null, null);
		this.lib = lib;
	}

	@Nullable
	public FutureSupplier<? extends Item> getItem(@Nullable String scheme, String id) {
		if (scheme == null) return ID.equals(id) ? completed(this) : null;

		switch (scheme) {
			case TvM3uItem.SCHEME:
				return completed(source(toSourceId(id)));
			case TvM3uGroupItem.SCHEME:
				return TvM3uGroupItem.create(this, id);
			case TvM3uTrackItem.SCHEME:
				return TvM3uTrackItem.create(this, id);
			case TvM3uEpgItem.SCHEME:
				return TvM3uEpgItem.create(this, id);
			default:
				return null;
		}
	}


	@Override
	protected FutureSupplier<String> buildTitle() {
		return completed(getLib().getContext().getString(me.aap.fermata.R.string.addon_name_tv));
	}

	@Override
	protected FutureSupplier<String> buildSubtitle() {
		return completed("");
	}

	@NonNull
	@Override
	public DefaultMediaLib getLib() {
		return lib;
	}

	@Override
	public MediaLib.BrowsableItem getParent() {
		return null;
	}

	@NonNull
	@Override
	public PreferenceStore getParentPreferenceStore() {
		return getLib();
	}

	@NonNull
	@Override
	public MediaLib.BrowsableItem getRoot() {
		return this;
	}

	@Override
	public boolean sortChildrenEnabled() {
		return false;
	}

	@Override
	public boolean getTitleSeqNumPref() {
		return false;
	}

	@Override
	protected FutureSupplier<List<Item>> listChildren() {
		int[] ids = getIntArrayPref(SOURCE_IDS);
		List<Item> children = new ArrayList<>(ids.length + 1);
		boolean hasFreeTv = false;
		for (int id : ids) {
			if (id <= 0) continue;
			TvM3uItem item = customSource(id);
			if (item == null) continue;
			hasFreeTv |= FreeTv.matches(item.getResource().getUrl());
			children.add(item);
		}
		if (!hasFreeTv) children.add(0, freeTv());
		return completed(children);
	}

	@Override
	protected String getScheme() {
		return TvM3uItem.SCHEME;
	}

	@Override
	protected void saveChildren(List<TvM3uItem> children) {
		applyIntArrayPref(SOURCE_IDS, FreeTv.customIds(children.stream()
				.mapToInt(t -> toSourceId(t.getId())).toArray()));
	}

	@Override
	public boolean isChildItemId(String id) {
		return id.startsWith(TvM3uTrackItem.SCHEME)
				|| id.startsWith(TvM3uGroupItem.SCHEME)
				|| id.startsWith(TvM3uItem.SCHEME);
	}

	public void addSource(TvM3uFile m3u) {
		if (FreeTv.matches(m3u.getUrl())) {
			TvM3uFileSystemProvider.removeSource(m3u);
			return;
		}
		int counter = getIntPref(SOURCE_COUNTER) + 1;
		Pref<Supplier<String>> id = Pref.s("M3UID#" + counter);

		try (PreferenceStore.Edit e = editPreferenceStore()) {
			e.setIntPref(SOURCE_COUNTER, counter);
			e.setStringPref(id, TvM3uFileSystem.getInstance().toId(m3u.getRid()));
		}

		addItem(TvM3uItem.create(this, m3u, counter));
	}

	@Override
	protected void itemRemoved(TvM3uItem i) {
		super.itemRemoved(i);
		TvM3uFileSystemProvider.removeSource(i.getResource());
	}

	@Nullable
	private TvM3uItem source(int id) {
		if (id == 0) return freeTv();
		return contains(getIntArrayPref(SOURCE_IDS), id) ? customSource(id) : null;
	}

	// Listing sources uses local preferences. A network outage must never make a saved
	// playlist disappear when the user subsequently adds or reorders another source.
	@Nullable
	private TvM3uItem customSource(int id) {
		String key = getStringPref(Pref.s("M3UID#" + id));
		if (key == null) return null;
		TvM3uFile file = new TvM3uFile(TvM3uFileSystem.getInstance().toRid(key));
		return (file.getUrl() == null) ? null : TvM3uItem.create(this, file, id);
	}

	private int toSourceId(String id) {
		return Integer.parseInt(id.substring(6));
	}
}
