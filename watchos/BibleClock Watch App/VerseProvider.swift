import Foundation

struct Verse: Decodable, Hashable {
    let b: String   // 3-letter book code, e.g. "Mar"
    let n: String   // full book name, e.g. "Mark"
    let t: String   // verse text
}

struct VerseRef {
    let verse: Verse
    let chapter: Int
    let verseNumber: Int
    let exactMatch: Bool   // false when we fell back to a nearby verse

    var reference: String { "\(verse.n) \(chapter):\(verseNumber)" }
    var shortReference: String { "\(verse.b) \(chapter):\(verseNumber)" }
}

/// Loads verses.json once and answers verse lookups by clock time.
final class VerseProvider {
    static let shared = VerseProvider()

    // data[chapter][verse] = [Verse, Verse, ...]
    private let data: [String: [String: [Verse]]]

    private init() {
        guard let url = Bundle.main.url(forResource: "verses", withExtension: "json"),
              let raw = try? Data(contentsOf: url),
              let decoded = try? JSONDecoder().decode([String: [String: [Verse]]].self, from: raw) else {
            self.data = [:]
            return
        }
        self.data = decoded
    }

    /// Look up the verse for a clock time. Hours wrap to 1-12 (12-hour clock).
    /// Minutes of 0 are treated as verse 1. Missing cells fall back to the
    /// nearest lower verse in the same chapter.
    func verse(for date: Date, use24Hour: Bool = false) -> VerseRef? {
        let cal = Calendar.current
        let hour24 = cal.component(.hour, from: date)
        let minute = cal.component(.minute, from: date)

        let chapter: Int
        if use24Hour {
            chapter = hour24 == 0 ? 24 : hour24
        } else {
            let h12 = hour24 % 12
            chapter = h12 == 0 ? 12 : h12
        }
        let targetVerse = minute == 0 ? 1 : minute

        guard let chapterMap = data[String(chapter)] else { return nil }

        // Deterministic-but-rotating book pick: changes once per day.
        let day = cal.ordinality(of: .day, in: .era, for: date) ?? 0

        // Try the exact verse, then walk down to find a covered one.
        for v in stride(from: targetVerse, through: 1, by: -1) {
            if let candidates = chapterMap[String(v)], !candidates.isEmpty {
                let pick = candidates[day % candidates.count]
                return VerseRef(
                    verse: pick,
                    chapter: chapter,
                    verseNumber: v,
                    exactMatch: v == targetVerse
                )
            }
        }
        return nil
    }
}
