import json
import re
from pathlib import Path

PATTERN = re.compile(
    r'Word\(english = "((?:[^"\\]|\\.)*)", turkish = "((?:[^"\\]|\\.)*)"\)'
)

FILES = {
    "A1": Path(r"c:\Users\ad493\Downloads\kelimelog_a1_temiz.txt"),
    "A2": Path(r"c:\Users\ad493\Downloads\kelimelog_a2_temiz.txt"),
    "B1": Path(r"c:\Users\ad493\Downloads\kelimelog_b1_temiz.txt"),
}

OUT = Path(__file__).resolve().parent.parent / "app" / "src" / "main" / "assets" / "words.json"


def parse_file(path: Path) -> list[dict[str, str]]:
    text = path.read_text(encoding="utf-8")
    words = []
    for match in PATTERN.finditer(text):
        words.append({"english": match.group(1), "turkish": match.group(2)})
    return words


def main() -> None:
    data = {level: parse_file(path) for level, path in FILES.items()}
    OUT.parent.mkdir(parents=True, exist_ok=True)
    OUT.write_text(json.dumps(data, ensure_ascii=False, indent=2), encoding="utf-8")
    for level, words in data.items():
        print(f"{level}: {len(words)} words")
    print(f"Total: {sum(len(w) for w in data.values())}")
    print(f"Written to {OUT}")


if __name__ == "__main__":
    main()
