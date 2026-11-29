import SwiftUI
import TabStack

struct Chat: Identifiable {
    let id = UUID()
    let name: String
    let unread: Int
}

// A tab is just three views: a header, an optional accessory on the right, and the content.
// Build them from your own data, so the stack can hold anything.
struct ChatsScreen: View {
    let chats = [
        Chat(name: "Design team", unread: 3),
        Chat(name: "Family", unread: 0),
        Chat(name: "Trip to Oran", unread: 12),
    ]

    var body: some View {
        TabStack(tabs: chats.map { chat in
            TabStackItem(tint: .stackTint(0.16, 0.13, 0.24)) {
                // Any header: here an avatar and a name
                HStack(spacing: 10) {
                    Circle().fill(Color.stackInk.opacity(0.2)).frame(width: 26, height: 26)
                    Text(chat.name)
                }
            } accessory: {
                // Any accessory, pinned to the right while the tab is closed
                if chat.unread > 0 {
                    Text("\(chat.unread)")
                        .font(.system(size: 13, weight: .bold))
                        .padding(.horizontal, 8)
                        .padding(.vertical, 3)
                        .background(Color.stackPositive, in: Capsule())
                        .foregroundStyle(Color.stackInkInverse)
                }
            } content: {
                // Any content for the open card
                Text("Messages with \(chat.name)")
            }
        }, background: {
            Color.stackBackdrop
        })
    }
}
