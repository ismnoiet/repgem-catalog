// swift-tools-version:5.9
import PackageDescription

let package = Package(
    name: "DropBanner",
    platforms: [.iOS(.v17), .macOS(.v14), .visionOS(.v1)],
    products: [
        .library(name: "DropBanner", targets: ["DropBanner"]),
        .library(name: "DropBannerDemo", targets: ["DropBannerDemo"]),
    ],
    targets: [
        .target(
            name: "DropBanner",
            path: "Sources/DropBanner"
        ),
        .target(
            name: "DropBannerDemo",
            dependencies: ["DropBanner"],
            path: "Sources/DropBannerDemo"
        ),
        .testTarget(
            name: "DropBannerTests",
            dependencies: ["DropBanner"],
            path: "Tests/DropBannerTests"
        ),
    ]
)
