import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeUIViewController
import com.defaultnotes.app.App
import com.defaultnotes.app.data.IosNoteStorage
import com.defaultnotes.app.data.IosPlatformActions
import com.defaultnotes.app.model.DeepLinkBus
import platform.UIKit.UIViewController

@OptIn(ExperimentalComposeUiApi::class)
@Suppress("unused")
fun main(initialDeepLink: String? = null): UIViewController = ComposeUIViewController(
    configure = {
        parallelRendering = true
    },
) {
    val storage = remember { IosNoteStorage() }
    val actions = remember { IosPlatformActions() }
    App(storage = storage, actions = actions, initialDeepLink = initialDeepLink)
}

@Suppress("unused")
fun handleIncomingDeepLink(uri: String) {
    DeepLinkBus.emit(uri)
}
