package com.shivapanchakshara.odia

import android.app.Application
import com.shivapanchakshara.odia.data.StotramPrefs
import com.shivapanchakshara.odia.data.StotramRepository

/**
 * Manual dependency container. The app is a single-activity, fully offline reader,
 * so a full DI framework would add build weight without earning it.
 */
class OdiaStotramApp : Application() {

    val stotramRepository: StotramRepository by lazy { StotramRepository(assets) }

    val stotramPrefs: StotramPrefs by lazy { StotramPrefs(this) }
}
