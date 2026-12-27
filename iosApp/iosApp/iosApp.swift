import SwiftUI
import shared

@main
struct DefaultNotesApp: App {
    @State private var launchLink: String? = LaunchLinkStore.shared.pending

    var body: some Scene {
        WindowGroup {
            ContentView(initialDeepLink: launchLink)
                .onOpenURL { url in
                    let raw = url.absoluteString
                    LaunchLinkStore.shared.pending = raw
                    Main_iosKt.handleIncomingDeepLink(uri: raw)
                }
        }
    }
}
