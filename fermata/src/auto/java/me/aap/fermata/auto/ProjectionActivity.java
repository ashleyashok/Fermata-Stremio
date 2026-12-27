package me.aap.fermata.auto;

import android.content.Context;
import android.content.Intent;
import android.media.projection.MediaProjectionManager;
import android.os.Bundle;

import androidx.activity.ComponentActivity;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import me.aap.utils.async.FutureSupplier;
import me.aap.utils.async.Promise;
import me.aap.utils.log.Log;

/** Request a fresh Android screen-sharing grant for the requesting Mirror session only. */
public class ProjectionActivity extends ComponentActivity {
	private static final String REQUEST = "mirrorRequest";
	private static int sequence;
	private static Promise<Intent> pending;
	private Promise<Intent> request;
	private final ActivityResultLauncher<Intent> capture = registerForActivityResult(
			new ActivityResultContracts.StartActivityForResult(), this::onCaptureResult);

	static FutureSupplier<Intent> start(Context app) {
		if (pending != null) pending.cancel();
		var p = pending = new Promise<>();
		p.onCompletion((result, err) -> {
			if (pending == p) pending = null;
		});
		try {
			app.startActivity(new Intent(app, ProjectionActivity.class)
					.putExtra(REQUEST, ++sequence).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
		} catch (Exception err) {
			Log.e(err, "Failed to start ProjectionActivity");
			p.completeExceptionally(err);
		}
		return p;
	}

	@Override
	protected void onCreate(Bundle state) {
		super.onCreate(state);
		if ((pending == null) || (getIntent().getIntExtra(REQUEST, -1) != sequence)) {
			finish();
			return;
		}
		request = pending;
		if (state != null) return; // The activity result registry restores an outstanding request.
		try {
			var manager = getSystemService(MediaProjectionManager.class);
			capture.launch(manager.createScreenCaptureIntent());
		} catch (RuntimeException err) {
			Log.e(err, "Screen sharing unavailable");
			request.cancel();
			finish();
		}
	}

	private void onCaptureResult(ActivityResult result) {
		if ((request != null) && (pending == request)) {
			if ((result.getResultCode() == RESULT_OK) && (result.getData() != null)) {
				request.complete(result.getData());
			} else {
				request.cancel();
			}
		}
		finish();
	}

	@Override
	protected void onDestroy() {
		if (!isChangingConfigurations() && (request != null) && (pending == request)) request.cancel();
		super.onDestroy();
	}
}
