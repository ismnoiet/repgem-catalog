// swift-tools-version:5.9
import PackageDescription

let package = Package(
    name: "TabStack",
    platforms: [.iOS(.v17), .macOS(.v14), .visionOS(.v1)],
    products: [
        .library(name: "TabStack", targets: ["TabStack"]),
        .library(name: "TabStackDemo", targets: ["TabStackDemo"]),
    ],
    targets: [
        .target(
            name: "TabStack",
            path: "Sources/TabStack"
        ),
        .target(
            name: "TabStackDemo",
            dependencies: ["TabStack"],
            path: "Sources/TabStackDemo"
        ),
        .testTarget(
            name: "TabStackTests",
            dependencies: ["TabStack"],
            path: "Tests/TabStackTests"
        ),
    ]
)
