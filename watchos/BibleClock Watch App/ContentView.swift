import SwiftUI

struct ContentView: View {
    @State private var now = Date()
    @State private var use24Hour = false

    private let timer = Timer.publish(every: 1, on: .main, in: .common).autoconnect()

    var body: some View {
        let ref = VerseProvider.shared.verse(for: now, use24Hour: use24Hour)
        VStack(spacing: 6) {
            Text(timeString)
                .font(.system(size: 36, weight: .light, design: .serif))
                .monospacedDigit()
                .minimumScaleFactor(0.6)

            if let ref {
                Text(ref.reference)
                    .font(.system(size: 13, weight: .semibold, design: .serif))
                    .foregroundStyle(.secondary)
                    .multilineTextAlignment(.center)

                ScrollView {
                    Text(ref.verse.t)
                        .font(.system(size: 14, design: .serif))
                        .multilineTextAlignment(.center)
                        .padding(.horizontal, 4)
                }

                if !ref.exactMatch {
                    Text("(no verse for this minute — showing nearest)")
                        .font(.system(size: 9))
                        .foregroundStyle(.tertiary)
                }
            } else {
                Text("Verses unavailable")
                    .font(.system(size: 12))
                    .foregroundStyle(.secondary)
            }
        }
        .padding(.vertical, 4)
        .onTapGesture(count: 2) { use24Hour.toggle() }
        .onReceive(timer) { tick in
            // Only refresh when the displayed minute actually changes,
            // to avoid re-rendering and re-picking a verse every second.
            let cal = Calendar.current
            if cal.component(.minute, from: tick) != cal.component(.minute, from: now) {
                now = tick
            }
        }
    }

    private var timeString: String {
        let f = DateFormatter()
        f.dateFormat = use24Hour ? "HH:mm" : "h:mm"
        return f.string(from: now)
    }
}

#Preview {
    ContentView()
}
