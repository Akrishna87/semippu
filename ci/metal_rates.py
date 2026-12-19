#!/usr/bin/env python3
"""Today's gold, silver and platinum rates per gram in Chennai, from Goodreturns, as metals.json.

The "Metal rates" workflow runs this twice a day and uploads the file to the metal-rates release, where the app
downloads it. Rates are before GST and making charges. Stdlib only.

  python3 ci/metal_rates.py OUT.json            # download the pages
  python3 ci/metal_rates.py OUT.json --pages D  # read saved pages D/gold.html, silver.html, platinum.html
"""
import datetime
import html
import json
import re
import sys
import urllib.request

PAGES = {
    "gold": "https://www.goodreturns.in/gold-rates/chennai.html",
    "silver": "https://www.goodreturns.in/silver-rates/chennai.html",
    "platinum": "https://www.goodreturns.in/platinum-price.html",
}
UA = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0 Safari/537.36"


def text(page):
    page = re.sub(r"<script.*?</script>|<style.*?</style>", " ", page, flags=re.S)
    return re.sub(r"\s+", " ", html.unescape(re.sub(r"<[^>]+>", " ", page)))


def num(s):
    return float(s.replace(",", ""))


RUPEES = r"₹\s?([\d,]+(?:\.\d+)?)"


def parse(pages):
    gold, silver, plat = (text(pages[k]) for k in ("gold", "silver", "platinum"))
    # "Today Gold Price Per Gram in Chennai (INR) Gram 24K 22K 18K 1 ₹12,748 (+11) ₹11,685 (+10) ₹9,560"
    m = re.search(r"Today Gold Price Per Gram in Chennai \(INR\) Gram 24K 22K 18K 1 " +
                  r" (?:\([^)]*\) )?".join([RUPEES] * 3), gold)
    if not m:
        sys.exit("gold: the per-gram table wasn't found")
    g24, g22, g18 = (num(x) for x in m.groups())
    m = re.search(r"Today Silver Price Per Gram/Kg in Chennai \(INR\) Gram Today Yesterday Change 1 " + RUPEES, silver)
    if not m:
        sys.exit("silver: the per-gram table wasn't found")
    ag = num(m.group(1))
    m = re.search(r"Today Platinum Price Per Gram in India \(INR\) Gram Today Yesterday Change 1 " + RUPEES, plat)
    if not m:
        sys.exit("platinum: the per-gram table wasn't found")
    pt = num(m.group(1))
    m = re.search(r"Gold Price on (\d{1,2} [A-Z][a-z]+ \d{4})", gold)
    if not m:
        sys.exit("gold: the date wasn't found")
    as_of = datetime.datetime.strptime(m.group(1), "%d %B %Y").date()

    per_gram = {"gold24": g24, "gold22": g22, "gold18": g18, "silver": ag, "platinum": pt}
    # The same checks the app makes, so a bad page never reaches anyone's phone.
    ok = 1000 <= g24 <= 100000 and g18 < g22 < g24 and 10 <= ag <= 5000 and 500 <= pt <= 50000
    if not ok:
        sys.exit(f"rates don't look right: {per_gram}")
    return {
        "asOf": as_of.isoformat(),
        "fetched": datetime.datetime.now(datetime.timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ"),
        "city": "Chennai",
        "source": "goodreturns.in",
        "perGram": per_gram,
    }


def main():
    out = sys.argv[1]
    if "--pages" in sys.argv:
        d = sys.argv[sys.argv.index("--pages") + 1]
        pages = {k: open(f"{d}/{k}.html", encoding="utf-8", errors="ignore").read() for k in PAGES}
    else:
        pages = {}
        for k, url in PAGES.items():
            req = urllib.request.Request(url, headers={"User-Agent": UA})
            with urllib.request.urlopen(req, timeout=30) as r:
                pages[k] = r.read().decode("utf-8", "ignore")
    rates = parse(pages)
    with open(out, "w") as f:
        json.dump(rates, f, indent=2)
        f.write("\n")
    print(json.dumps(rates))


if __name__ == "__main__":
    main()
