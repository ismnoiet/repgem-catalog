// swift-tools-version:5.9
import PackageDescription

let package = Package(
    name: "CosmicOrb",
    platforms: [.iOS(.v17), .macOS(.v14), .visionOS(.v1)],
    products: [
        .library(name: "CosmicOrb", targets: ["CosmicOrb"]),
        .library(name: "CosmicOrbDemo", targets: ["CosmicOrbDemo"]),
    ],
    targets: [
        .target(
            name: "CosmicOrb",
            path: "Sources/CosmicOrb",
            resources: [.process("Shaders")]
        ),
        .target(
            name: "CosmicOrbDemo",
            dependencies: ["CosmicOrb"],
            path: "Sources/CosmicOrbDemo"
        ),
        .testTarget(
            name: "CosmicOrbTests",
            dependencies: ["CosmicOrb"],
            path: "Tests/CosmicOrbTests"
        ),
    ]
)
