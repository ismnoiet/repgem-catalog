//
//  Demos.swift
//  TabStackDemo
//
//  Author: ismnoiet
//  Minimum supported: iOS 17 (macOS 14, visionOS 1)
//
//  The three examples: a smart home (4 tabs), a wallet (3 tabs) and a ride request (2 tabs).
//  All names, amounts and addresses are fictional. Icons are SF Symbols.
//
import SwiftUI
import TabStack

// MARK: - Shared building blocks

private struct Panel<Content: View>: View {
    let content: Content
    init(@ViewBuilder _ content: () -> Content) { self.content = content() }
    var body: some View {
        content
            .padding(14)
            .frame(maxWidth: .infinity, alignment: .leading)
            .background(Color.stackInk.opacity(0.06), in: RoundedRectangle(cornerRadius: 16, style: .continuous))
    }
}

private struct Rule: View {
    var body: some View { Rectangle().fill(Color.stackInk.opacity(0.08)).frame(height: 1) }
}

private struct ListRow: View {
    let icon: String
    let title: String
    var subtitle: String? = nil
    var trailing: String? = nil
    var trailingColor: Color = Color.stackInk

    var body: some View {
        HStack(spacing: 12) {
            Image(systemName: icon)
                .font(.system(size: 15))
                .frame(width: 34, height: 34)
                .background(Color.stackInk.opacity(0.08), in: RoundedRectangle(cornerRadius: 10, style: .continuous))
            VStack(alignment: .leading, spacing: 2) {
                Text(title).font(.system(size: 16, weight: .medium))
                if let subtitle {
                    Text(subtitle).font(.system(size: 13)).foregroundStyle(Color.stackInk.opacity(0.5))
                }
            }
            Spacer()
            if let trailing {
                Text(trailing).font(.system(size: 15, weight: .medium)).foregroundStyle(trailingColor)
            }
        }
        .foregroundStyle(Color.stackInk)
        .padding(.vertical, 10)
    }
}

private struct Scroller<Content: View>: View {
    let content: Content
    init(@ViewBuilder _ content: () -> Content) { self.content = content() }
    var body: some View {
        ScrollView(showsIndicators: false) {
            VStack(spacing: 12) {
                content
                Color.clear.frame(height: 80)
            }
            .padding(.horizontal, 14)
        }
    }
}

/// The main action above the stack. The stack gives it a 60 pt tall slot.
private struct TopButton: View {
    let title: String
    var body: some View {
        Button {} label: {
            Text(title)
                .font(.system(size: 17, weight: .semibold))
                .foregroundStyle(Color.stackInkInverse)
                .frame(maxWidth: .infinity, maxHeight: .infinity)
                .background(Color.stackInk, in: Capsule())
        }
    }
}

/// A small rounded label used under the headline of each backdrop.
private struct Pill: View {
    let text: String
    var body: some View {
        Text(text)
            .font(.system(size: 13, weight: .medium))
            .foregroundStyle(Color.stackInk.opacity(0.8))
            .padding(.horizontal, 12).padding(.vertical, 7)
            .background(Color.stackInk.opacity(0.08), in: Capsule())
    }
}

/// A soft coloured glow behind a headline.
private struct Glow: View {
    let color: Color
    var body: some View {
        Circle()
            .fill(RadialGradient(colors: [color.opacity(0.32), .clear], center: .center, startRadius: 0, endRadius: 190))
            .frame(width: 380, height: 380)
    }
}

// MARK: - 1. Smart home (4 tabs)

struct HomeExample: View {
    var body: some View {
        TabStack(tabs: [
            TabStackItem("Lights", icon: "lightbulb.fill", detail: "2 on", tint: .stackTint(0.17, 0.14, 0.09)) {
                Scroller {
                    Panel {
                        VStack(spacing: 0) {
                            SwitchRow("Living room", on: true)
                            Rule().padding(.vertical, 6)
                            SwitchRow("Kitchen", on: true)
                            Rule().padding(.vertical, 6)
                            SwitchRow("Bedroom", on: false)
                        }
                    }
                }
            },
            TabStackItem("Climate", icon: "thermometer.medium", detail: "21°", tint: .stackTint(0.10, 0.15, 0.19)) { ClimateContent() },
            TabStackItem("Security", icon: "lock.shield.fill", detail: "Locked", tint: .stackTint(0.10, 0.14, 0.13)) {
                Scroller {
                    Panel {
                        VStack(spacing: 0) {
                            ListRow(icon: "lock.fill", title: "Front door", trailing: "Locked", trailingColor: Color.stackPositive)
                            Rule()
                            ListRow(icon: "car.fill", title: "Garage", trailing: "Closed", trailingColor: Color.stackPositive)
                            Rule()
                            ListRow(icon: "video.fill", title: "Porch camera", trailing: "Online")
                        }
                    }
                }
            },
            TabStackItem("Scenes", icon: "sparkles", detail: "4", tint: .stackTint(0.12, 0.11, 0.17)) {
                Scroller {
                    HStack(spacing: 12) { scene("sunrise.fill", "Morning"); scene("popcorn.fill", "Movie") }
                    HStack(spacing: 12) { scene("figure.walk.departure", "Away"); scene("moon.stars.fill", "Night") }
                }
            },
        ], background: { HomeBackground() }, top: { TopButton(title: "All off") })
    }

    private func scene(_ icon: String, _ name: String) -> some View {
        VStack(spacing: 8) {
            Image(systemName: icon).font(.system(size: 24))
            Text(name).font(.system(size: 15, weight: .medium))
        }
        .foregroundStyle(Color.stackInk)
        .frame(maxWidth: .infinity, minHeight: 92)
        .background(Color.stackInk.opacity(0.08), in: RoundedRectangle(cornerRadius: 16, style: .continuous))
    }
}

private struct HomeBackground: View {
    var body: some View {
        ZStack(alignment: .top) {
            LinearGradient(colors: [.stackWash(0.22, 0.16, 0.08), .stackWash(0.05, 0.04, 0.04)], startPoint: .top, endPoint: .bottom)
            Glow(color: .orange).offset(y: -10)
            VStack(spacing: 18) {
                ZStack {
                    Circle().stroke(Color.stackInk.opacity(0.10), lineWidth: 10)
                    Circle().trim(from: 0, to: 0.7)
                        .stroke(Color.orange, style: StrokeStyle(lineWidth: 10, lineCap: .round))
                        .rotationEffect(.degrees(-90))
                    VStack(spacing: 0) {
                        Text("21°").font(.system(size: 60, weight: .bold))
                        Text("inside").font(.system(size: 15)).foregroundStyle(Color.stackInk.opacity(0.6))
                    }
                    .foregroundStyle(Color.stackInk)
                }
                .frame(width: 190, height: 190)
                HStack(spacing: 8) { Pill(text: "2 lights on"); Pill(text: "Doors locked") }
            }
            .padding(.top, 118)
        }
        .ignoresSafeArea()
    }
}

private struct SwitchRow: View {
    let label: String
    @State private var on: Bool
    init(_ label: String, on: Bool) { self.label = label; _on = State(initialValue: on) }
    var body: some View {
        Toggle(label, isOn: $on)
            .tint(Color.stackPositive)
            .foregroundStyle(Color.stackInk)
            .padding(.vertical, 6)
    }
}

private struct ClimateContent: View {
    @State private var degrees = 21
    var body: some View {
        Scroller {
            Panel {
                VStack(spacing: 14) {
                    Text("Living room").font(.system(size: 15)).foregroundStyle(Color.stackInk.opacity(0.6))
                    HStack(spacing: 28) {
                        stepper("minus") { degrees -= 1 }
                        Text("\(degrees)°").font(.system(size: 56, weight: .bold)).foregroundStyle(Color.stackInk)
                        stepper("plus") { degrees += 1 }
                    }
                    Text("Heating to \(degrees)°").font(.system(size: 14)).foregroundStyle(Color.stackInk.opacity(0.5))
                }
                .frame(maxWidth: .infinity)
            }
        }
    }
    private func stepper(_ icon: String, _ action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Image(systemName: icon).font(.system(size: 18, weight: .semibold)).foregroundStyle(Color.stackInk)
                .frame(width: 48, height: 48).background(Color.stackInk.opacity(0.1), in: Circle())
        }
    }
}

// MARK: - 2. Wallet (3 tabs)

struct WalletExample: View {
    var body: some View {
        TabStack(tabs: [
            TabStackItem("Activity", icon: "arrow.left.arrow.right", detail: "4 new", tint: .stackTint(0.10, 0.15, 0.13)) {
                Scroller {
                    Panel {
                        VStack(spacing: 0) {
                            ListRow(icon: "cup.and.saucer.fill", title: "Corner Coffee", subtitle: "Today, 8:12", trailing: "−$4.50")
                            Rule()
                            ListRow(icon: "briefcase.fill", title: "Salary", subtitle: "Yesterday", trailing: "+$3,200.00", trailingColor: Color.stackPositive)
                            Rule()
                            ListRow(icon: "cart.fill", title: "Fresh Market", subtitle: "Monday", trailing: "−$62.18")
                            Rule()
                            ListRow(icon: "tram.fill", title: "City Transit", subtitle: "Sunday", trailing: "−$2.75")
                        }
                    }
                }
            },
            TabStackItem("Cards", icon: "creditcard.fill", detail: "2", tint: .stackTint(0.09, 0.13, 0.12)) {
                Scroller {
                    WalletCard(name: "Everyday", number: "•••• 4417", colors: [Color(red: 0.2, green: 0.7, blue: 0.5), Color(red: 0.1, green: 0.35, blue: 0.4)])
                    WalletCard(name: "Savings", number: "•••• 9032", colors: [Color(red: 0.5, green: 0.4, blue: 0.9), Color(red: 0.2, green: 0.15, blue: 0.45)])
                }
            },
            TabStackItem("Limits", icon: "gauge.with.dots.needle.33percent", detail: "$320 left", tint: .stackTint(0.08, 0.12, 0.11)) { LimitsContent() },
        ], background: { WalletBackground() }, top: { TopButton(title: "Send money") })
    }
}

private struct WalletBackground: View {
    private let points: [CGFloat] = [0.25, 0.40, 0.33, 0.55, 0.48, 0.66, 0.60, 0.85]

    var body: some View {
        ZStack(alignment: .top) {
            LinearGradient(colors: [.stackWash(0.05, 0.25, 0.20), .stackWash(0.02, 0.06, 0.06)], startPoint: .top, endPoint: .bottom)
            Glow(color: .green).offset(y: -10)
            VStack(spacing: 8) {
                Text("Total balance").font(.system(size: 15)).foregroundStyle(Color.stackInk.opacity(0.6))
                Text("$12,480.50").font(.system(size: 46, weight: .bold)).foregroundStyle(Color.stackInk)
                Pill(text: "+2.4% this month")
                sparkline.frame(width: 250, height: 64).padding(.top, 16)
            }
            .padding(.top, 118)
        }
        .ignoresSafeArea()
    }

    private var sparkline: some View {
        GeometryReader { geo in
            let pts = points.enumerated().map { i, v in
                CGPoint(x: geo.size.width * CGFloat(i) / CGFloat(points.count - 1), y: geo.size.height * (1 - v))
            }
            ZStack {
                Path { p in
                    p.move(to: pts[0])
                    pts.dropFirst().forEach { p.addLine(to: $0) }
                }
                .stroke(Color.stackPositive, style: StrokeStyle(lineWidth: 3, lineCap: .round, lineJoin: .round))
                Circle().fill(Color.stackPositive).frame(width: 9, height: 9).position(pts[pts.count - 1])
            }
        }
    }
}

private struct WalletCard: View {
    let name: String
    let number: String
    let colors: [Color]
    var body: some View {
        VStack(alignment: .leading) {
            Text(name).font(.system(size: 17, weight: .semibold))
            Spacer()
            Text(number).font(.system(size: 20, weight: .medium, design: .monospaced))
        }
        .foregroundStyle(.white)
        .padding(18)
        .frame(maxWidth: .infinity, minHeight: 150, alignment: .leading)
        .background(LinearGradient(colors: colors, startPoint: .topLeading, endPoint: .bottomTrailing),
                    in: RoundedRectangle(cornerRadius: 18, style: .continuous))
    }
}

private struct LimitsContent: View {
    @State private var online = true
    @State private var contactless = true

    var body: some View {
        Scroller {
            Panel {
                VStack(alignment: .leading, spacing: 10) {
                    HStack {
                        Text("Daily spending").font(.system(size: 16, weight: .medium))
                        Spacer()
                        Text("$180 of $500").font(.system(size: 14)).foregroundStyle(Color.stackInk.opacity(0.6))
                    }
                    GeometryReader { geo in
                        ZStack(alignment: .leading) {
                            Capsule().fill(Color.stackInk.opacity(0.1))
                            Capsule().fill(Color.stackPositive).frame(width: geo.size.width * 0.36)
                        }
                    }
                    .frame(height: 8)
                }
                .foregroundStyle(Color.stackInk)
            }
            Panel {
                VStack(spacing: 0) {
                    Toggle("Online payments", isOn: $online)
                    Rule().padding(.vertical, 10)
                    Toggle("Contactless", isOn: $contactless)
                }
                .tint(Color.stackPositive)
                .foregroundStyle(Color.stackInk)
            }
        }
    }
}

// MARK: - 3. Ride request (2 tabs)

struct RideExample: View {
    var body: some View {
        TabStack(tabs: [
            TabStackItem("Trip", icon: "map.fill", detail: "$14.80", tint: .stackTint(0.11, 0.13, 0.17)) {
                Scroller {
                    Panel {
                        VStack(spacing: 0) {
                            ListRow(icon: "mappin.circle.fill", title: "Central Station", subtitle: "Pickup")
                            Rule()
                            ListRow(icon: "flag.checkered", title: "Harbor Street 12", subtitle: "Drop-off")
                            Rule()
                            ListRow(icon: "creditcard.fill", title: "Fare", subtitle: "Card •••• 4417", trailing: "$14.80")
                        }
                    }
                }
            },
            TabStackItem("Safety", icon: "shield.lefthalf.filled", detail: "On", tint: .stackTint(0.09, 0.11, 0.15)) {
                Scroller {
                    Panel {
                        VStack(spacing: 0) {
                            ListRow(icon: "location.fill", title: "Share trip status", trailing: "›")
                            Rule()
                            ListRow(icon: "person.crop.circle.badge.exclamationmark", title: "Emergency contact", trailing: "›")
                            Rule()
                            ListRow(icon: "flag.fill", title: "Report an issue", trailing: "›")
                        }
                    }
                }
            },
        ], background: { RideBackground() }, top: { TopButton(title: "Confirm ride") })
    }
}

private struct RideBackground: View {
    var body: some View {
        ZStack(alignment: .top) {
            LinearGradient(colors: [.stackWash(0.10, 0.14, 0.22), .stackWash(0.03, 0.04, 0.07)], startPoint: .top, endPoint: .bottom)
            Glow(color: .blue).offset(y: -10)
            VStack(spacing: 10) {
                Image(systemName: "car.fill")
                    .font(.system(size: 38))
                    .foregroundStyle(Color.stackPositive)
                    .frame(width: 96, height: 96)
                    .background(Color.stackPositive.opacity(0.16), in: Circle())
                    .padding(.bottom, 8)
                Text("Arrives in 4 min").font(.system(size: 30, weight: .bold)).foregroundStyle(Color.stackInk)
                Text("Silver sedan · 4F-218").font(.system(size: 15)).foregroundStyle(Color.stackInk.opacity(0.6))
                VStack(spacing: 6) {
                    ZStack(alignment: .leading) {
                        Capsule().fill(Color.stackInk.opacity(0.12))
                        Capsule().fill(Color.stackPositive).frame(width: 170)
                    }
                    .frame(width: 240, height: 6)
                    HStack {
                        Text("Driver").font(.system(size: 12)); Spacer(); Text("You").font(.system(size: 12))
                    }
                    .foregroundStyle(Color.stackInk.opacity(0.5))
                    .frame(width: 240)
                }
                .padding(.top, 14)
            }
            .padding(.top, 118)
        }
        .ignoresSafeArea()
    }
}
