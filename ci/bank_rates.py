"""Builds app/src/main/assets/banks.json, the bank rates Selvam shows, from rate comparison pages.

Each product comes from one page, read as an HTML table. Sites change their layout, so after running this, look at
the summary it prints: a product that suddenly has no banks means its parser needs fixing.

Usage: python3 ci/bank_rates.py [--pages DIR] [--date YYYY-MM-DD]
  --pages DIR  read saved pages from DIR (named as in PAGES below, plus .html) instead of downloading them
"""
import argparse, datetime, html, html.parser, json, os, re, sys, urllib.request

PAGES = {
    "pb-home": "https://www.paisabazaar.com/home-loan/interest-rates/",
    "pb-personal": "https://www.paisabazaar.com/personal-loan/interest-rates/",
    "pb-gold": "https://www.paisabazaar.com/gold-loan/interest-rates/",
    "pb-property": "https://www.paisabazaar.com/loan-against-property/interest-rates/",
    "pb-fd": "https://www.paisabazaar.com/fixed-deposit/",
    "pb-savings": "https://www.paisabazaar.com/savings-account/interest-rates/",
    "bb-car": "https://www.bankbazaar.com/car-loan-interest-rate.html",
    "bb-home": "https://www.bankbazaar.com/home-loan-interest-rate.html",
    "bb-rd": "https://www.bankbazaar.com/recurring-deposit-rates.html",
    "bb-gold": "https://www.bankbazaar.com/gold-loan.html",
}

# The comparison tables above leave out many banks' loans. Each site also has a page per bank; for a bank the tables
# miss, these are tried in order and the first headline rate found is used. {slug} is the bank's name in lower case,
# with & as "and" and spaces as hyphens ("city-union-bank").
BANK_PAGES = {
    "gold": ["https://www.paisabazaar.com/{slug}/gold-loan/"],
    "personal": ["https://www.paisabazaar.com/{slug}/personal-loan/", "https://www.bankbazaar.com/{slug}-personal-loan.html"],
    "car": ["https://www.bankbazaar.com/{slug}-car-loan.html"],
}

# (id, name, sector, website, names the pages use for it, lower-cased with everything but letters and & removed)
BANKS = [
    ("sbi", "State Bank of India", "Public", "https://sbi.co.in", ["statebankofindia", "sbi", "sbibank"]),
    ("pnb", "Punjab National Bank", "Public", "https://www.pnbindia.in", ["punjabnationalbank", "pnb", "punjabnationalbankpnb"]),
    ("bob", "Bank of Baroda", "Public", "https://www.bankofbaroda.in", ["bankofbaroda", "bob"]),
    ("canara", "Canara Bank", "Public", "https://canarabank.com", ["canarabank"]),
    ("union", "Union Bank of India", "Public", "https://www.unionbankofindia.co.in", ["unionbankofindia", "unionbank"]),
    ("boi", "Bank of India", "Public", "https://bankofindia.co.in", ["bankofindia", "boi"]),
    ("indian", "Indian Bank", "Public", "https://www.indianbank.in", ["indianbank"]),
    ("central", "Central Bank of India", "Public", "https://www.centralbankofindia.co.in", ["centralbankofindia"]),
    ("iob", "Indian Overseas Bank", "Public", "https://www.iob.in", ["indianoverseasbank", "iob"]),
    ("uco", "UCO Bank", "Public", "https://www.ucobank.com", ["ucobank"]),
    ("bom", "Bank of Maharashtra", "Public", "https://bankofmaharashtra.in", ["bankofmaharashtra"]),
    ("psb", "Punjab & Sind Bank", "Public", "https://punjabandsindbank.co.in", ["punjab&sindbank", "punjabandsindbank"]),
    ("hdfc", "HDFC Bank", "Private", "https://www.hdfcbank.com", ["hdfcbank", "hdfcbanklimited", "hdfchomeloans"]),
    ("icici", "ICICI Bank", "Private", "https://www.icicibank.com", ["icicibank"]),
    ("axis", "Axis Bank", "Private", "https://www.axisbank.com", ["axisbank", "axisbanklimited"]),
    ("kotak", "Kotak Mahindra Bank", "Private", "https://www.kotak.com", ["kotakmahindrabank", "kotakmahindra", "kotakmahindrabankltd"]),
    ("indusind", "IndusInd Bank", "Private", "https://www.indusind.com", ["indusindbank", "induslndbank"]),
    ("yes", "Yes Bank", "Private", "https://www.yesbank.in", ["yesbank"]),
    ("idfc", "IDFC First Bank", "Private", "https://www.idfcfirstbank.com", ["idfcfirstbank"]),
    ("federal", "Federal Bank", "Private", "https://www.federalbank.co.in", ["federalbank"]),
    ("sib", "South Indian Bank", "Private", "https://www.southindianbank.com", ["southindianbank"]),
    ("kvb", "Karur Vysya Bank", "Private", "https://www.kvb.co.in", ["karurvysyabank"]),
    ("cub", "City Union Bank", "Private", "https://www.cityunionbank.com", ["cityunionbank"]),
    ("tmb", "Tamilnad Mercantile Bank", "Private", "https://www.tmb.in", ["tamilnadmercantilebank", "tmb"]),
    ("bandhan", "Bandhan Bank", "Private", "https://www.bandhanbank.com", ["bandhanbank"]),
]
ALIAS = {a: b[0] for b in BANKS for a in b[4]}


class Tables(html.parser.HTMLParser):
    def __init__(self):
        super().__init__()
        self.tables, self.row, self.cell, self.depth = [], None, None, 0

    def handle_starttag(self, tag, attrs):
        if tag == "table":
            self.tables.append([]); self.depth += 1
        elif tag == "tr" and self.depth:
            self.row = []
        elif tag in ("td", "th") and self.row is not None:
            self.cell = []
        elif tag == "br" and self.cell is not None:
            self.cell.append(" ")

    def handle_endtag(self, tag):
        if tag == "table":
            self.depth -= 1
        elif tag in ("td", "th") and self.cell is not None and self.row is not None:
            self.row.append(re.sub(r"\s+", " ", "".join(self.cell)).strip()); self.cell = None
        elif tag == "tr" and self.row is not None and self.tables:
            self.tables[-1].append(self.row); self.row = None

    def handle_data(self, data):
        if self.cell is not None:
            self.cell.append(data)


def tables(page):
    p = Tables(); p.feed(page); return p.tables


def bank_of(name):
    key = re.sub(r"[^a-z&]", "", name.lower().replace("rd interest rates", ""))
    return ALIAS.get(key)


def percents(text):
    """The % a year figures in a cell, ignoring per-month rates and amounts."""
    if re.search(r"per month|contact", text, re.I):
        return []
    return [float(x) for x in re.findall(r"(\d+(?:\.\d+)?)\s*%", text) if 0 < float(x) < 40]


def rows(page, first_col_has_bank=True):
    for t in tables(page):
        for r in t:
            if len(r) >= 2 and (b := bank_of(r[0])):
                yield b, r


def loans_from(page, col=1):
    """Starting rates (and the top of the range, when given) from a lender | rate table."""
    out = {}
    for b, r in rows(page):
        nums = percents(r[col])
        if not nums or b in out:
            continue
        ranged = re.search(r"\d\s*%?\s*(?:p\.a\.)?\s*(?:-|–|to)\s*\d", r[col])
        out[b] = {"min": nums[0], "max": nums[1]} if ranged and len(nums) > 1 and nums[1] > nums[0] else {"min": nums[0]}
    return out


def fd_from(page):
    """The highest general FD rate, and the extra for senior citizens where the page gives it."""
    fd, extra = {}, {}
    for t in tables(page):
        head = " ".join(t[0]).lower() if t else ""
        for r in t:
            b = bank_of(r[0]) if r else None
            if not b or len(r) < 2:
                continue
            if "highest" in head or "highest" in " ".join(t[1]).lower() if len(t) > 1 else False:
                try:
                    v = float(r[1])
                    fd[b] = {"max": max(v, fd.get(b, {}).get("max", 0))}
                except ValueError:
                    pass
            if "senior" in head and "additional" in head and len(r) >= 6:
                nums = [float(x) for x in re.findall(r"\d+(?:\.\d+)?", r[5])]
                if nums:
                    extra[b] = {"min": min(nums), "max": max(nums)} if len(nums) > 1 else {"min": nums[0], "max": nums[0]}
    return fd, extra


def rd_from(page):
    """The lowest and highest RD rate across the tenure columns (1, 3, 5 and more years)."""
    seen = {}
    for t in tables(page):
        head = " ".join(t[0]).lower() if t else ""
        if "year" not in head:
            continue   # skip the older 'from X to Y' table; the per-tenure tables are kept current
        for r in t[1:]:
            b = bank_of(r[0]) if r else None
            if b:
                seen.setdefault(b, []).extend(percents(" ".join(f"{c}%" if re.fullmatch(r"\d+(\.\d+)?", c) else c for c in r[1:])))
    return {b: {"min": min(v), "max": max(v)} for b, v in seen.items() if v}


def savings_from(page):
    """The basic rate (first table), up to the best rate on higher balances (the later tables)."""
    base, top = {}, {}
    for i, t in enumerate(tables(page)):
        for r in t:
            b = bank_of(r[0]) if r else None
            nums = percents(r[1]) if b and len(r) > 1 else []
            if not nums:
                continue
            if i == 0:
                base.setdefault(b, nums[0])
            top[b] = max(top.get(b, 0), max(nums))
    out = {}
    for b, v in base.items():
        out[b] = {"min": v, "max": max(v, top.get(b, v))}
    return out


def page_text(page):
    page = re.sub(r"<script.*?</script>|<style.*?</style>|<head.*?</head>|<nav.*?</nav>|<header.*?</header>", " ", page, flags=re.S)
    return re.sub(r"\s+", " ", html.unescape(re.sub(r"<[^>]+>", " ", page)))


def headline(page):
    """A bank's own page's first "Interest rate ... x% (to y%)": its headline rate, as {min} or {min, max}."""
    s = page_text(page)
    pct = r"(\d{1,2}(?:\.\d{1,2})?)\s*%"
    for m in re.finditer(r"(?i)interest rates?\b", s):
        w = s[m.end():m.end() + 70]
        r = re.match(r"[^%\d]{0,40}?" + pct + r"(?:\s*(?:p\.?a\.?)?\s*(?:-|–|to)\s*" + pct + r")?", w)
        if r:
            lo, hi = float(r.group(1)), float(r.group(2)) if r.group(2) else None
            if 5 <= lo <= 30 and (hi is None or lo <= hi <= 36):
                return {"min": lo, "max": hi} if hi and hi > lo else {"min": lo}
    return None


def slug(name):
    return name.lower().replace("&", "and").replace(" ", "-").replace("--", "-").replace("--", "-")


def fill_from_bank_pages(products, pages_dir, used):
    """Fills the gaps the comparison tables leave in [BANK_PAGES]' products from each bank's own page there."""
    for product, urls in BANK_PAGES.items():
        for bid, name, *_ in BANKS:
            if bid in products[product]:
                continue
            for i, url in enumerate(urls):
                url = url.format(slug=slug(name))
                try:
                    page = fetch(f"{product}-{bid}-{i}", pages_dir, url)
                except (OSError, ValueError):   # no such page (404), or not saved
                    continue
                if rate := headline(page):
                    products[product][bid] = rate
                    used.add(url)
                    break


def fetch(name, pages_dir, url=None):
    if pages_dir:
        with open(os.path.join(pages_dir, name + ".html"), encoding="utf-8", errors="replace") as f:
            return f.read()
    req = urllib.request.Request(url or PAGES[name], headers={"User-Agent": "Mozilla/5.0 (Linux; Android 14) Chrome/124 Mobile"})
    with urllib.request.urlopen(req, timeout=60) as r:
        return r.read().decode("utf-8", "replace")


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--pages")
    ap.add_argument("--date", default=datetime.date.today().isoformat())
    ap.add_argument("--out", default=os.path.join(os.path.dirname(__file__), "..", "app/src/main/assets/banks.json"))
    a = ap.parse_args()
    p = {n: fetch(n, a.pages) for n in PAGES}

    home = loans_from(p["bb-home"])
    home.update(loans_from(p["pb-home"]))   # Paisabazaar's starting rates first; BankBazaar fills the gaps
    for b, v in loans_from(p["bb-home"]).items():
        home.setdefault(b, v)
    fd, senior = fd_from(p["pb-fd"])
    products = {
        "savings": savings_from(p["pb-savings"]),
        "fd": fd,
        "fdSenior": senior,
        "rd": rd_from(p["bb-rd"]),
        "home": home,
        "car": loans_from(p["bb-car"]),
        "personal": loans_from(p["pb-personal"]),
        "gold": loans_from(p["pb-gold"]),
        "property": loans_from(p["pb-property"]),
    }
    for b, v in loans_from(p["bb-gold"]).items():
        products["gold"].setdefault(b, v)
    used = set(PAGES.values())
    fill_from_bank_pages(products, a.pages, used)
    banks = []
    for bid, name, sector, site, _ in BANKS:
        rates = {k: v[bid] for k, v in products.items() if bid in v}
        banks.append({"id": bid, "name": name, "sector": sector, "site": site, "rates": rates})
    data = {
        "asOf": a.date,
        "sources": sorted(used),
        "banks": banks,
    }
    with open(a.out, "w", encoding="utf-8") as f:
        json.dump(data, f, ensure_ascii=False, indent=1)
        f.write("\n")
    print(f"Wrote {a.out} for {a.date}")
    for k, v in products.items():
        print(f"  {k:9} {len(v):2} banks  missing: {', '.join(b[0] for b in BANKS if b[0] not in v) or 'none'}")
    if any(len(v) < 5 for k, v in products.items() if k not in ("gold", "fdSenior")):
        sys.exit("A product has fewer than 5 banks: its page or parser has probably changed.")


if __name__ == "__main__":
    main()
