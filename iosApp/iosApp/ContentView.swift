import UIKit
import SwiftUI
import Shared

struct ComposeView: UIViewControllerRepresentable {
    func makeUIViewController(context: Self.Context) -> UIViewController {
        #if DEBUG
        let showGallery = ProcessInfo.processInfo.arguments.contains("-designSystemGallery")
        #else
        let showGallery = false
        #endif
        return MainViewControllerKt.MainViewController(showDesignSystemGallery: showGallery)
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Self.Context) {}
}

struct ContentView: View {
    var body: some View {
        ComposeView()
            .ignoresSafeArea()
    }
}
