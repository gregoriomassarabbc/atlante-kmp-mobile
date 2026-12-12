import SwiftUI
import Shared

@main
struct iOSApp: App {
    init() {
        #if DEBUG
        ApplicationAssemblyKt.initializeApplication(isDevelopmentBuild: true)
        #else
        ApplicationAssemblyKt.initializeApplication(isDevelopmentBuild: false)
        #endif
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}
