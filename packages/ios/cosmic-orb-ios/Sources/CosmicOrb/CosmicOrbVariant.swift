//
//  CosmicOrbVariant.swift
//
//  Author: ismnoiet
//  Minimum supported: iOS 17 (macOS 14, visionOS 1)
//
//  36 ready-made looks in four families. Every one is deterministic: the same variant always draws
//  the same sky.
//
import Foundation

public struct CosmicOrbVariant: Hashable, Identifiable, Sendable {
    /// Stable name, for example "nebula-violet-02".
    public let id: String
    public var theme: CosmicOrbTheme

    public init(_ id: String, _ theme: CosmicOrbTheme) {
        self.id = id
        self.theme = theme
    }

    /// A custom variant from your own theme.
    public init(custom theme: CosmicOrbTheme, id: String = "custom") {
        self.id = id
        self.theme = theme
    }

    public var family: CosmicOrbFamily { theme.family }

    /// Finds a preset by id, for example `CosmicOrbVariant(id: "core-teal-01")`.
    public init?(id: String) {
        guard let found = Self.all.first(where: { $0.id == id }) else { return nil }
        self = found
    }

    public static let `default` = CosmicOrbVariant.coreTeal01

    /// The presets that belong to one family.
    public static func presets(in family: CosmicOrbFamily) -> [CosmicOrbVariant] {
        all.filter { $0.family == family }
    }

    // MARK: Presets

    public static let coreBlue01 = CosmicOrbVariant("core-blue-01", CosmicOrbTheme(
        family: .core, seed: 5.016,
        base: 0x131A2E,
        primary: 0x2563EB, secondary: 0xFF2D87, highlight: 0xFFD086,
        ambient: .default))
    public static let coreBlue02 = CosmicOrbVariant("core-blue-02", CosmicOrbTheme(
        family: .core, seed: 4.401,
        base: 0x0E1A34,
        primary: 0x5C8DFF, secondary: 0x3452D9, highlight: 0xDCE8FF,
        ambient: .default))
    public static let coreCyan01 = CosmicOrbVariant("core-cyan-01", CosmicOrbTheme(
        family: .core, seed: 1.573,
        base: 0x0A2438,
        primary: 0x3DA5D9, secondary: 0x5FC9D8, highlight: 0xA6E5E5,
        ambient: .default))
    public static let coreLime01 = CosmicOrbVariant("core-lime-01", CosmicOrbTheme(
        family: .core, seed: 1.542,
        base: 0x1A3A20,
        primary: 0x7BAE48, secondary: 0xA8B85C, highlight: 0xF4E4A8,
        ambient: .default))
    public static let coreLime02 = CosmicOrbVariant("core-lime-02", CosmicOrbTheme(
        family: .core, seed: 3.431,
        base: 0x12240E,
        primary: 0x9BE84C, secondary: 0x3ED598, highlight: 0xEAFFC9,
        ambient: .default))
    public static let coreOrange01 = CosmicOrbVariant("core-orange-01", CosmicOrbTheme(
        family: .core, seed: 0.287,
        base: 0x301004,
        primary: 0xFF7A18, secondary: 0xFFB340, highlight: 0xFF4E2A,
        ambient: .default))
    public static let coreOrange02 = CosmicOrbVariant("core-orange-02", CosmicOrbTheme(
        family: .core, seed: 4.701,
        base: 0x2E1408,
        primary: 0xFF8A4C, secondary: 0xFFC24B, highlight: 0xFF5E62,
        ambient: .default))
    public static let coreRed01 = CosmicOrbVariant("core-red-01", CosmicOrbTheme(
        family: .core, seed: 1.577,
        base: 0x2A0A10,
        primary: 0xFF3B4E, secondary: 0xB01C3A, highlight: 0xFF9860,
        ambient: .default))
    public static let coreTeal01 = CosmicOrbVariant("core-teal-01", CosmicOrbTheme(
        family: .core, seed: 4.6,
        base: 0x07262B,
        primary: 0x00C2A8, secondary: 0x38E1FF, highlight: 0xFFC65C,
        ambient: .init(travel: 10, scale: 1, duration: 7, delay: 0)))
    public static let coreYellow01 = CosmicOrbVariant("core-yellow-01", CosmicOrbTheme(
        family: .core, seed: 0.224,
        base: 0x2E1E04,
        primary: 0xFFD54A, secondary: 0xFFB300, highlight: 0xFFF3B0,
        ambient: .default))
    public static let deepFieldBlue01 = CosmicOrbVariant("deep-field-blue-01", CosmicOrbTheme(
        family: .deepField, seed: 2.619,
        base: 0x0E1230,
        primary: 0x8FA8FF, secondary: 0x5B6CFF, highlight: 0xE8ECFF,
        ambient: .default))
    public static let deepFieldBlue02 = CosmicOrbVariant("deep-field-blue-02", CosmicOrbTheme(
        family: .deepField, seed: 0.757,
        base: 0x14161C,
        primary: 0x9AA6B8, secondary: 0x5E6B80, highlight: 0xE6ECF5,
        ambient: .default))
    public static let deepFieldCyan01 = CosmicOrbVariant("deep-field-cyan-01", CosmicOrbTheme(
        family: .deepField, seed: 5.402,
        base: 0x0F2024,
        primary: 0x5FB7C4, secondary: 0x33808F, highlight: 0xDDF4F7,
        ambient: .default))
    public static let deepFieldGreen01 = CosmicOrbVariant("deep-field-green-01", CosmicOrbTheme(
        family: .deepField, seed: 1.89,
        base: 0x0C2414,
        primary: 0x57D98A, secondary: 0x2FA05C, highlight: 0xDFFBE9,
        ambient: .default))
    public static let deepFieldOrange01 = CosmicOrbVariant("deep-field-orange-01", CosmicOrbTheme(
        family: .deepField, seed: 2.167,
        base: 0x221408,
        primary: 0xD9A05B, secondary: 0xA0693A, highlight: 0xFFE0B8,
        ambient: .default))
    public static let deepFieldTeal01 = CosmicOrbVariant("deep-field-teal-01", CosmicOrbTheme(
        family: .deepField, seed: 1.778,
        base: 0x0A2220,
        primary: 0x63D8C2, secondary: 0x2E9E8C, highlight: 0xDFFCF4,
        ambient: .default))
    public static let deepFieldTeal02 = CosmicOrbVariant("deep-field-teal-02", CosmicOrbTheme(
        family: .deepField, seed: 6.142,
        base: 0x0F1F24,
        primary: 0x5EEAD4, secondary: 0x99F6E4, highlight: 0xE0F2FE,
        ambient: .default))
    public static let deepFieldYellow01 = CosmicOrbVariant("deep-field-yellow-01", CosmicOrbTheme(
        family: .deepField, seed: 2.497,
        base: 0x171310,
        primary: 0xE8C98A, secondary: 0xB08A50, highlight: 0xFFF2D8,
        ambient: .default))
    public static let nebulaBlue01 = CosmicOrbVariant("nebula-blue-01", CosmicOrbTheme(
        family: .nebula, seed: 0.484,
        base: 0x1B1E33,
        primary: 0xC7CFFF, secondary: 0x9FB4E8, highlight: 0xF2F4FF,
        ambient: .default))
    public static let nebulaCyan01 = CosmicOrbVariant("nebula-cyan-01", CosmicOrbTheme(
        family: .nebula, seed: 0.432,
        base: 0x2E4250,
        primary: 0x7DBED4, secondary: 0xC5A8E8, highlight: 0xF4F4F8,
        ambient: .default))
    public static let nebulaOrange01 = CosmicOrbVariant("nebula-orange-01", CosmicOrbTheme(
        family: .nebula, seed: 0.108,
        base: 0x301608,
        primary: 0xFFB25C, secondary: 0xFF7E45, highlight: 0xFFE9CE,
        ambient: .default))
    public static let nebulaOrange02 = CosmicOrbVariant("nebula-orange-02", CosmicOrbTheme(
        family: .nebula, seed: 0.365,
        base: 0x251106,
        primary: 0xFFAD33, secondary: 0xE86A2C, highlight: 0xFFE2A8,
        ambient: .default))
    public static let nebulaPink01 = CosmicOrbVariant("nebula-pink-01", CosmicOrbTheme(
        family: .nebula, seed: 4.083,
        base: 0x241627,
        primary: 0xFFC9E0, secondary: 0xE4A8FF, highlight: 0xFFE9F4,
        ambient: .init(travel: 5, scale: 1.03, duration: 7.8, delay: 0.4)))
    public static let nebulaRed01 = CosmicOrbVariant("nebula-red-01", CosmicOrbTheme(
        family: .nebula, seed: 1.692,
        base: 0x2A1418,
        primary: 0xFF9DA0, secondary: 0xFFC6A8, highlight: 0xFFE8E0,
        ambient: .default))
    public static let nebulaViolet01 = CosmicOrbVariant("nebula-violet-01", CosmicOrbTheme(
        family: .nebula, seed: 1.995,
        base: 0x1C0A2B,
        primary: 0xA24DFF, secondary: 0xFF4DD8, highlight: 0x6E8BFF,
        ambient: .init(travel: 9, scale: 1, duration: 7, delay: 0)))
    public static let nebulaViolet02 = CosmicOrbVariant("nebula-violet-02", CosmicOrbTheme(
        family: .nebula, seed: 3.978,
        base: 0x1A1430,
        primary: 0xA78BFA, secondary: 0xF0ABFC, highlight: 0xE0E7FF,
        ambient: .default))
    public static let nebulaYellow01 = CosmicOrbVariant("nebula-yellow-01", CosmicOrbTheme(
        family: .nebula, seed: 1.461,
        base: 0x26200C,
        primary: 0xFFE08A, secondary: 0xF4C14F, highlight: 0xFFF8E0,
        ambient: .default))
    public static let spiralBlue01 = CosmicOrbVariant("spiral-blue-01", CosmicOrbTheme(
        family: .spiral, seed: 1.258,
        base: 0x141B26,
        primary: 0x7FA6C9, secondary: 0x4A7196, highlight: 0xDCE8F2,
        ambient: .default))
    public static let spiralCyan01 = CosmicOrbVariant("spiral-cyan-01", CosmicOrbTheme(
        family: .spiral, seed: 1.285,
        base: 0x0A1B2E,
        primary: 0x38BDF8, secondary: 0x0E7BD1, highlight: 0xCFF2FF,
        ambient: .init(travel: 5, scale: 1.03, duration: 9.1, delay: 0.8)))
    public static let spiralCyan02 = CosmicOrbVariant("spiral-cyan-02", CosmicOrbTheme(
        family: .spiral, seed: 2.502,
        base: 0x101B2E,
        primary: 0x7DBED4, secondary: 0x6E8BFF, highlight: 0xA24DFF,
        ambient: .init(travel: 9, scale: 1, duration: 7, delay: 0)))
    public static let spiralCyan03 = CosmicOrbVariant("spiral-cyan-03", CosmicOrbTheme(
        family: .spiral, seed: 3.465,
        base: 0x101632,
        primary: 0x4CC9F0, secondary: 0x7B5CFF, highlight: 0xB8F1FF,
        ambient: .default))
    public static let spiralCyan04 = CosmicOrbVariant("spiral-cyan-04", CosmicOrbTheme(
        family: .spiral, seed: 0.825,
        base: 0x0E2030,
        primary: 0x4FC3F7, secondary: 0x8BE38B, highlight: 0xE1F7FF,
        ambient: .default))
    public static let spiralOrange01 = CosmicOrbVariant("spiral-orange-01", CosmicOrbTheme(
        family: .spiral, seed: 2.289,
        base: 0x5C4030,
        primary: 0xD86A3D, secondary: 0xFFB873, highlight: 0xFFE3C2,
        ambient: .default))
    public static let spiralOrange02 = CosmicOrbVariant("spiral-orange-02", CosmicOrbTheme(
        family: .spiral, seed: 1.878,
        base: 0x26160C,
        primary: 0xE88B4E, secondary: 0xC9653A, highlight: 0xF7D9B8,
        ambient: .default))
    public static let spiralPink01 = CosmicOrbVariant("spiral-pink-01", CosmicOrbTheme(
        family: .spiral, seed: 6.05,
        base: 0x2A0F22,
        primary: 0xFF7ECB, secondary: 0xD14FFF, highlight: 0xFFDCF2,
        ambient: .init(travel: 5, scale: 1.03, duration: 6.5, delay: 0)))
    public static let spiralViolet01 = CosmicOrbVariant("spiral-violet-01", CosmicOrbTheme(
        family: .spiral, seed: 5.961,
        base: 0x221434,
        primary: 0xC084FC, secondary: 0xF0A6FF, highlight: 0xFFD1EC,
        ambient: .default))

    /// All 36 presets, sorted by id.
    public static let all: [CosmicOrbVariant] = [
        coreBlue01,
        coreBlue02,
        coreCyan01,
        coreLime01,
        coreLime02,
        coreOrange01,
        coreOrange02,
        coreRed01,
        coreTeal01,
        coreYellow01,
        deepFieldBlue01,
        deepFieldBlue02,
        deepFieldCyan01,
        deepFieldGreen01,
        deepFieldOrange01,
        deepFieldTeal01,
        deepFieldTeal02,
        deepFieldYellow01,
        nebulaBlue01,
        nebulaCyan01,
        nebulaOrange01,
        nebulaOrange02,
        nebulaPink01,
        nebulaRed01,
        nebulaViolet01,
        nebulaViolet02,
        nebulaYellow01,
        spiralBlue01,
        spiralCyan01,
        spiralCyan02,
        spiralCyan03,
        spiralCyan04,
        spiralOrange01,
        spiralOrange02,
        spiralPink01,
        spiralViolet01,
    ]
}
