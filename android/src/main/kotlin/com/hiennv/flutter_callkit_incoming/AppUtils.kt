package com.hiennv.flutter_callkit_incoming

import android.content.Context
import android.content.Intent
import android.os.Bundle

object AppUtils {
    fun getAppIntent(context: Context, action: String? = null, data: Bundle? = null): Intent? {
        val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)?.cloneFilter()
        // OOAK: answering a call must resume the app, not relaunch it.
        //
        // getLaunchIntentForPackage() hands back ACTION_MAIN + CATEGORY_LAUNCHER,
        // and cloneFilter() keeps the category. The action is overwritten below,
        // but the category stays, so the system treats accepting a call as a
        // launcher start — splash and launch animation included — even when the
        // app is already open in front of the user.
        //
        // FLAG_ACTIVITY_CLEAR_TOP made it worse: it destroys everything above the
        // launch activity, so the user loses wherever they were and Flutter's
        // route stack with it. SINGLE_TOP + REORDER_TO_FRONT is enough to bring
        // the existing task forward and deliver the intent through onNewIntent;
        // NEW_TASK covers the case where the app is not running at all, since
        // this is started from a notification/service context.
        intent?.removeCategory(Intent.CATEGORY_LAUNCHER)
        intent?.addFlags(
            Intent.FLAG_ACTIVITY_NEW_TASK
                or Intent.FLAG_ACTIVITY_SINGLE_TOP
                or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
        )
        intent?.putExtra(FlutterCallkitIncomingPlugin.EXTRA_CALLKIT_CALL_DATA, data)
        intent?.action = action
        return intent
    }
}