// swift-tools-version:5.9
import PackageDescription

let package = Package(
    name: "PixelGlow",
    platforms: [.iOS(.v17), .macOS(.v14)],
    products: [
        .library(name: "PixelGlow", targets: ["PixelGlow"]),
        .library(name: "PixelGlowDemo", targets: ["PixelGlowDemo"]),
    ],
    targets: [
        .target(
            name: "PixelGlow",
            path: "Sources/PixelGlow",
            resources: [.process("Shaders")]   // compiles PixelGlow.metal into the bundle's metallib
        ),
        .target(
            name: "PixelGlowDemo",
            dependencies: ["PixelGlow"],
            path: "Sources/PixelGlowDemo"
        ),
        .testTarget(
            name: "PixelGlowTests",
            dependencies: ["PixelGlow"],
            path: "Tests/PixelGlowTests"
        ),
    ]
)
