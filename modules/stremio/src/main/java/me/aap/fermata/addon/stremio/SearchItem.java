package me.aap.fermata.addon.stremio;

import static me.aap.utils.async.Completed.completed;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.LinkedBlockingQueue;

import me.aap.fermata.media.lib.MediaLib.Item;
import me.aap.utils.async.FutureSupplier;
import me.aap.utils.async.Promise;
import me.aap.utils.log.Log;

/**
 * Search results across every add-on catalog that supports the "search" extra.
 */
final class SearchItem extends StremioBrowsable {
	static final String SCHEME = "stremioq";
	final String query;

	private SearchItem(String id, StremioRootItem root, String query) {
		super(id, root, root.getLib().getContext().getString(R.string.stremio_search_results, query),
				null, null);
		this.query = query;
	}

	static SearchItem get(StremioRootItem root, String query) {
		String id = Ids.join(SCHEME, query);
		return cached(root.getLib(), id, SearchItem.class, () -> new SearchItem(id, root, query));
	}

	static FutureSupplier<SearchItem> create(StremioRootItem root, String id) {
		return completed(get(root, Ids.split(SCHEME, id)[0]));
	}

	private record Response(Addon owner, String type, JSONArray metas) {}

	@Override
	protected FutureSupplier<List<Item>> listChildren() {
		List<Addon> addons = getStremioRoot().getAddons();
		Promise<List<Item>> result = new Promise<>();
		StremioApi.async(() -> {
			AddonDeadline deadline = new AddonDeadline();
			var ready = new LinkedBlockingQueue<Response>();
			int total = 0;
			String extra = StremioApi.extra("search", query);
			for (Addon a : addons) {
				for (JSONObject c : a.getSearchCatalogs()) {
					String type = c.optString("type");
					total++;
					StremioApi.catalog(a, type, c.optString("id"), extra).onCompletion((metas, err) -> {
						if (err != null) Log.w(err, "Stremio search failed for add-on ", a.getName());
						ready.add(new Response(a, type, metas));
					});
				}
			}

			List<Item> children = new ArrayList<>();
			Set<String> seen = new HashSet<>();
			// Keep matches in arrival order so later responses never move a visible tile.
			for (int n = 1; n <= total && !result.isCancelled(); n++) {
				Response response = deadline.next(ready);
				if (response == null) break;
				JSONArray metas = response.metas();
				if (metas == null) continue;
				int before = children.size();
				for (int j = 0; j < metas.length(); j++) {
					JSONObject m = metas.optJSONObject(j);
					if ((m == null) || m.optString("id").isEmpty()) continue;
					if (!m.has("type")) m = new JSONObject(m.toString()).put("type", response.type());
					if (seen.add(m.optString("type") + '/' + m.optString("id")))
						children.add(MetaItem.get(this, m, response.owner()));
				}
				if ((n < total) && (before != children.size()))
					result.setProgress(new ArrayList<>(children), n, total);
			}
			return children;
		}).onCompletionSupply(result);
		return result;
	}
}
