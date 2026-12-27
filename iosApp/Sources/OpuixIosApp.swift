import Foundation
import Metal
import OpuixGallery
import SwiftUI
import UIKit

@main
struct OpuixIosApp: App {
    private let hasMetalGpu: Bool

    init() {
        hasMetalGpu = MTLCreateSystemDefaultDevice() != nil
    }

    var body: some Scene {
        WindowGroup {
            if hasMetalGpu {
                ComposeGalleryView()
                    .ignoresSafeArea()
            } else {
                HeadlessVerificationView()
            }
        }
    }
}

private struct ComposeGalleryView: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController {
        MainViewControllerKt.MainViewController()
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}

private struct HeadlessVerificationView: View {
    private let verificationStatus: String
    private let appVersion: String
    private let buildNumber: String
    @State private var tapCount: Int = 0

    init() {
        let status = MainViewControllerKt.verifyIosRuntimeAndFonts()
        NSLog("OPUIX_IOS_VERIFY: %@", status)
        fputs("OPUIX_IOS_VERIFY: \(status)\n", stderr)
        fflush(stderr)
        guard status.hasPrefix("OK|") else {
            fatalError("Opuix iOS runtime verification failed: \(status)")
        }
        verificationStatus = status
        let info = Bundle.main.infoDictionary
        appVersion = info?["CFBundleShortVersionString"] as? String ?? "0.1.5"
        buildNumber = info?["CFBundleVersion"] as? String ?? "6"
    }

    var body: some View {
        ZStack {
            Color(red: 0.980, green: 0.973, blue: 0.961)
                .ignoresSafeArea()

            VStack(spacing: 18) {
                Text("OPUIX")
                    .font(.system(size: 13, weight: .semibold))
                    .tracking(2.2)
                    .foregroundColor(Color(red: 0.561, green: 0.290, blue: 0.298))
                    .padding(.horizontal, 14)
                    .padding(.vertical, 6)
                    .background(
                        Capsule()
                            .fill(Color(red: 0.561, green: 0.290, blue: 0.298).opacity(0.12))
                    )

                Text("Opuix Gallery iOS")
                    .font(.system(size: 28, weight: .semibold, design: .serif))
                    .foregroundColor(Color(red: 0.125, green: 0.118, blue: 0.110))

                Text("v\(appVersion) (\(buildNumber))")
                    .font(.system(size: 15, weight: .medium, design: .monospaced))
                    .foregroundColor(Color(red: 0.36, green: 0.34, blue: 0.32))

                Text(verificationStatus)
                    .font(.system(size: 13, weight: .regular, design: .monospaced))
                    .foregroundColor(Color(red: 0.22, green: 0.20, blue: 0.18))
                    .multilineTextAlignment(.center)
                    .padding(.horizontal, 16)
                    .padding(.vertical, 10)
                    .background(
                        RoundedRectangle(cornerRadius: 12, style: .continuous)
                            .fill(Color.white)
                            .overlay(
                                RoundedRectangle(cornerRadius: 12, style: .continuous)
                                    .stroke(Color(red: 0.88, green: 0.86, blue: 0.83), lineWidth: 1)
                            )
                    )

                Button {
                    tapCount += 1
                    NSLog("OPUIX_IOS_TAP: count=%d", tapCount)
                } label: {
                    Text("Verify Tap (\(tapCount))")
                        .font(.system(size: 15, weight: .semibold))
                        .foregroundColor(.white)
                        .padding(.horizontal, 24)
                        .padding(.vertical, 12)
                        .background(
                            Capsule()
                                .fill(Color(red: 0.561, green: 0.290, blue: 0.298))
                        )
                }
                .padding(.top, 8)
            }
            .padding(24)
        }
    }
}
