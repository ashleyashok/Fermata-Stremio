package me.aap.fermata.auto;

import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.app.Application;
import android.content.Intent;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, application = Application.class)
public class ProjectionActivityTest {
	@Test
	public void onlyApprovedConsentWithDataCompletesTheRequest() {
		for (int code : new int[]{Activity.RESULT_CANCELED, Activity.RESULT_OK}) {
			for (Intent data : new Intent[]{null, new Intent("test-grant")}) {
				Application app = RuntimeEnvironment.getApplication();
				var request = ProjectionActivity.start(app);
				Intent launch = shadowOf(app).getNextStartedActivityForResult().intent;
				try (var controller = Robolectric.buildActivity(ProjectionActivity.class, launch).setup()) {
					var activity = shadowOf(controller.get());
					var dialog = activity.getNextStartedActivityForResult();
					assertNotNull(dialog);
					assertFalse(request.isDone());
					activity.receiveResult(dialog.intent, code, data);
					if ((code == Activity.RESULT_OK) && (data != null)) {
						assertEquals(data.getAction(), request.getOrThrow().getAction());
					} else {
						assertTrue(request.isCancelled());
					}
					assertNull(activity.getNextStartedActivityForResult());
				}
			}
		}
	}

	@Test
	public void staleLaunchCannotConsumeANewerRequest() {
		Application app = RuntimeEnvironment.getApplication();
		var old = ProjectionActivity.start(app);
		Intent stale = shadowOf(app).getNextStartedActivityForResult().intent;
		var current = ProjectionActivity.start(app);
		assertTrue(old.isCancelled());
		try (var controller = Robolectric.buildActivity(ProjectionActivity.class, stale).create()) {
			assertTrue(controller.get().isFinishing());
			assertFalse(current.isDone());
		} finally {
			current.cancel();
		}
	}
}
