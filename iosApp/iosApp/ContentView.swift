import SwiftUI
import UIKit
import shared

final class LaunchLinkStore {
    static let shared = LaunchLinkStore()
    var pending: String?
}

struct ComposeView: UIViewControllerRepresentable {
    let initialDeepLink: String?

    func makeUIViewController(context: Context) -> UIViewController {
        Main_iosKt.main(initialDeepLink: initialDeepLink)
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}

struct ContentView: View {
    let initialDeepLink: String?

    var body: some View {
        ComposeView(initialDeepLink: initialDeepLink)
            .ignoresSafeArea(.keyboard)
            .ignoresSafeArea(.all)
    }
}
