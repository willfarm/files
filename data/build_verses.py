"""Generate verses.json: a clock-friendly subset of the KJV Bible.

For each (chapter C in 1..24, verse V in 1..59), collect every book that
actually contains C:V along with the verse text. The watch face uses this to
look up the verse matching the current time HH:MM.
"""
import json, re, sys, os

# 3-letter book codes for compact display
BOOK_CODES = {
    'gn':'Gen','ex':'Exo','lv':'Lev','nm':'Num','dt':'Deu','js':'Jos','jud':'Jdg',
    'rt':'Rut','1sm':'1Sa','2sm':'2Sa','1kgs':'1Ki','2kgs':'2Ki','1ch':'1Ch','2ch':'2Ch',
    'ezr':'Ezr','ne':'Neh','et':'Est','job':'Job','ps':'Psa','prv':'Pro','ec':'Ecc',
    'so':'Sng','is':'Isa','jr':'Jer','lm':'Lam','ez':'Eze','dn':'Dan','ho':'Hos',
    'jl':'Joe','am':'Amo','ob':'Oba','jn':'Jon','mi':'Mic','na':'Nah','hk':'Hab',
    'zp':'Zep','hg':'Hag','zc':'Zec','ml':'Mal','mt':'Mat','mk':'Mar','lk':'Luk',
    'jo':'Jhn','act':'Act','rm':'Rom','1co':'1Co','2co':'2Co','gl':'Gal','eph':'Eph',
    'ph':'Php','cl':'Col','1ts':'1Th','2ts':'2Th','1tm':'1Ti','2tm':'2Ti','tt':'Tit',
    'phm':'Phm','hb':'Heb','jm':'Jas','1pe':'1Pe','2pe':'2Pe','1jo':'1Jn','2jo':'2Jn',
    '3jo':'3Jn','jd':'Jud','re':'Rev'
}

def clean(text: str) -> str:
    # Strip italic-marker braces and translator notes like {Heb. ...}
    text = re.sub(r'\{[^}]*\}', '', text)
    text = re.sub(r'\s+', ' ', text).strip()
    return text

def main(src_path: str, dst_path: str):
    with open(src_path, encoding='utf-8-sig') as f:
        bible = json.load(f)

    # out[chapter][verse] = [{"b": "Mat", "n": "Matthew", "t": "..."}, ...]
    out = {str(c): {} for c in range(1, 25)}
    for book in bible:
        abbrev = book['abbrev']
        name = book.get('name') or BOOK_CODES.get(abbrev, abbrev)
        code = BOOK_CODES.get(abbrev, abbrev[:3].title())
        for ci, chapter in enumerate(book['chapters'], start=1):
            if ci > 24:
                break
            for vi, verse in enumerate(chapter, start=1):
                if vi > 59:
                    break
                text = clean(verse)
                if not text:
                    continue
                out[str(ci)].setdefault(str(vi), []).append({
                    'b': code, 'n': name, 't': text
                })

    # Stats
    total = sum(len(v) for c in out.values() for v in c.values())
    coverage = 0
    missing = []
    for c in range(1, 25):
        for v in range(1, 60):
            if out[str(c)].get(str(v)):
                coverage += 1
            else:
                missing.append(f'{c}:{v}')
    print(f'Total verse entries: {total}', file=sys.stderr)
    print(f'Covered (chapter,verse) pairs: {coverage}/{24*59}', file=sys.stderr)
    if missing:
        print(f'Missing: {missing[:10]}{"..." if len(missing)>10 else ""}', file=sys.stderr)

    with open(dst_path, 'w', encoding='utf-8') as f:
        json.dump(out, f, ensure_ascii=False, separators=(',', ':'))
    print(f'Wrote {dst_path} ({os.path.getsize(dst_path)} bytes)', file=sys.stderr)

if __name__ == '__main__':
    src = sys.argv[1] if len(sys.argv) > 1 else 'kjv.json'
    dst = sys.argv[2] if len(sys.argv) > 2 else 'verses.json'
    main(src, dst)
