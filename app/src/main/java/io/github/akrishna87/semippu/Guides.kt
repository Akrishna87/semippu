package io.github.akrishna87.semippu

/** A document to ask for: what it is and where to get it. */
data class Doc(val name: String, val what: String, val where: String)

/** Part of a guide: some text, numbered steps, documents, or a list of points. */
data class Section(
    val title: String,
    val text: String = "",
    val steps: List<String> = emptyList(),
    val docs: List<Doc> = emptyList(),
    val points: List<Pair<String, String>> = emptyList(),
)

data class Guide(val id: String, val name: String, val subtitle: String, val intro: String, val sections: List<Section>)

private const val TNREGINET = "tnreginet.gov.in"
private const val ESERVICES = "eservices.tn.gov.in"

private val landDocs = listOf(
    Doc(
        "Sale deed and parent documents",
        "The seller's registered sale deed, and the deeds before it, so you can follow who owned the land for the " +
            "last 30 years without a gap. Names, survey number and extent must match in every deed.",
        "Originals from the seller. Certified copies from the Sub-Registrar office where each was registered, or " +
            "apply on $TNREGINET.",
    ),
    Doc(
        "Encumbrance Certificate (EC), 30 years",
        "Every registered transaction on the survey number: sales, mortgages, gifts, court attachments. It should " +
            "show the chain of sale deeds and no loan that is still open.",
        "Free to view and download on $TNREGINET (Encumbrance Certificate › search by survey number), or from the " +
            "Sub-Registrar office.",
    ),
    Doc(
        "Patta",
        "The revenue record of who owns the land, with its survey and sub-division number, extent and type (wet or " +
            "dry). It must be in the seller's name. Chitta (the older register of the same) is now shown with it.",
        "Online on $ESERVICES (View Patta & FMB / Chitta / TSLR), or the Taluk office. The VAO can confirm it.",
    ),
    Doc(
        "Adangal (A-Register extract)",
        "The village account of the land's use and nature: whether it is cultivated, poramboke (government land) " +
            "or classified otherwise. It shows whether the land can be sold and built on.",
        "From the VAO (Village Administrative Officer) or the Taluk office; many villages on $ESERVICES.",
    ),
    Doc(
        "FMB sketch",
        "The Field Measurement Book drawing of the survey number: its shape, sides and neighbours. Measure the " +
            "plot on site and check it matches, including the road access.",
        "Online on $ESERVICES, or the Taluk surveyor. A licensed surveyor can measure the site against it.",
    ),
    Doc(
        "Layout approval (DTCP or CMDA)",
        "For a plot in a layout: the approval letter and approved layout plan with your plot number on it. CMDA " +
            "approves layouts in the Chennai Metropolitan Area, DTCP in the rest of Tamil Nadu. Banks lend only on " +
            "approved plots; a panchayat-only approval isn't enough, and unapproved plots need regularisation.",
        "From the seller or promoter. Check the approval number on the DTCP or CMDA website or office.",
    ),
    Doc(
        "Guideline value",
        "The government's minimum value for the street or survey number. Stamp duty is charged on the higher of " +
            "the guideline value and the price you pay.",
        "Search by village and survey number on $TNREGINET (Guideline Value).",
    ),
    Doc(
        "Property tax and land tax receipts",
        "Show the seller has paid the local body (corporation, municipality or panchayat) to date.",
        "From the seller; the local body's office or website.",
    ),
    Doc(
        "Seller's identity, and how they got the land",
        "Aadhaar and PAN of every owner. If the land was inherited: death certificate and legal heir certificate, " +
            "and all heirs must sign. If sold through a power of attorney: the registered POA, and the owner's " +
            "confirmation that it hasn't been cancelled.",
        "From the seller; legal heir certificates from the Taluk office (Tahsildar).",
    ),
    Doc(
        "Bank NOC, if the land has a loan",
        "If the EC shows a mortgage, the lender's letter that it's paid off and the title documents are released.",
        "From the seller's bank.",
    ),
    Doc(
        "Advocate's legal opinion",
        "A lawyer's report on the title after reading all the above. Your bank gets its own for the loan; one for " +
            "yourself is worth it before paying an advance.",
        "Your advocate, or the bank's panel advocate.",
    ),
)

private val yourDocs = Doc(
    "Your own documents for the loan",
    "Aadhaar, PAN, photos; salary slips for 3–6 months, Form 16 or ITRs for 2–3 years (business owners: ITRs, " +
        "profit and loss statement, GST returns); bank statements for 6 months; statements of any other loans.",
    "Your employer, the income tax portal and your bank.",
)

val guides = listOf(
    Guide(
        "landGuide", "Buying land", "Plot loan process and documents in Tamil Nadu",
        "What to check before buying a plot in Tamil Nadu, and how a plot (land) loan works.",
        listOf(
            Section(
                "Plot loans",
                "Banks lend on residential plots in approved layouts, usually 60–80% of the value, for up to about " +
                    "15–20 years. They don't lend on agricultural land. A plot loan alone gets no income tax " +
                    "benefit; a plot plus construction loan does once the house is built.",
            ),
            Section(
                "Steps",
                steps = listOf(
                    "Pick the plot and check it is in a DTCP or CMDA approved layout, with road access.",
                    "Collect copies of the documents below from the seller and check them yourself: names, survey " +
                        "number and extent should match everywhere.",
                    "Pay only a small advance, against a written sale agreement saying it is refundable if the " +
                        "title isn't clear.",
                    "Apply for the loan with your documents and the property's.",
                    "The bank's advocate checks the title (legal opinion) and its engineer values the plot " +
                        "(technical valuation).",
                    "The bank sanctions the loan, with the amount, rate and conditions in a sanction letter.",
                    "Register the sale deed at the Sub-Registrar office. Stamp duty and registration fee are paid " +
                        "on the higher of the guideline value and the price (currently 7% + 2%; confirm on $TNREGINET). " +
                        "The bank pays the seller directly.",
                    "The original deed stays with the bank until the loan is repaid.",
                    "Get the patta transferred to your name: usually automatic after registration, otherwise apply " +
                        "on $ESERVICES or at the Taluk office. Then update the property tax.",
                ),
            ),
            Section("Documents to verify", docs = landDocs + yourDocs),
        ),
    ),
    Guide(
        "homeGuide", "Buying a flat or villa", "Home loan process and documents in Tamil Nadu",
        "What to check before buying an apartment, a villa or an independent house in Tamil Nadu, and how the home " +
            "loan works. For a flat you buy two things: an undivided share of the land (UDS) and the building on it.",
        listOf(
            Section(
                "Steps",
                steps = listOf(
                    "Check how much you can borrow: banks keep all your EMIs under about half your take-home pay, " +
                        "and lend up to 75–90% of the value. A credit score above 750 gets the better rates.",
                    "Check the project: TNRERA registration, approvals, and whether banks have already approved it " +
                        "(an approved project makes the loan quicker).",
                    "Pay the booking amount and sign the agreement for sale. Under RERA, a builder can't take more " +
                        "than 10% before registering that agreement.",
                    "Apply for the loan with your documents and the property's.",
                    "The bank checks the title and approvals and values the property, then sanctions the loan.",
                    "Register the sale deed for your UDS (and, for a flat being built, the construction agreement) " +
                        "at the Sub-Registrar office.",
                    "The bank pays: all at once for a ready flat, or in stages as construction progresses. Until " +
                        "it's fully paid out you pay interest only (pre-EMI) on what has been paid.",
                    "On completion: check the completion certificate, take possession, and move the electricity " +
                        "connection, water and property tax to your name. Get the patta for your UDS.",
                ),
            ),
            Section(
                "Documents to verify",
                docs = listOf(
                    Doc(
                        "Title of the land",
                        "The same checks as for a plot: parent sale deeds for 30 years, EC for 30 years, patta, " +
                            "FMB sketch. They will be in the landowner's or the builder's name.",
                        "From the builder; verify on $TNREGINET and $ESERVICES.",
                    ),
                    Doc(
                        "Joint development agreement and power of attorney",
                        "If the landowner and the builder are different people: the registered agreement giving " +
                            "the builder the right to build and sell, and how the flats are shared between them.",
                        "From the builder; certified copies from the Sub-Registrar office.",
                    ),
                    Doc(
                        "Planning permit and approved building plan",
                        "CMDA (Chennai area) or DTCP and local body approval, with the number of floors and units. " +
                            "Check the building matches it: extra floors that aren't approved can't be registered " +
                            "or get a completion certificate.",
                        "From the builder; check with CMDA, DTCP or the local body.",
                    ),
                    Doc(
                        "TNRERA registration",
                        "Projects on more than 500 sq m or with more than 8 flats must be registered. The RERA site " +
                            "shows the approvals, the promised completion date and the builder's quarterly progress.",
                        "Search the project on rera.tn.gov.in.",
                    ),
                    Doc(
                        "Agreement for sale and construction agreement",
                        "What you're buying (flat number, carpet and super built-up area, UDS in sq ft, car park), " +
                            "the price, payment stages, completion date and penalty for delay.",
                        "Drafted by the builder; read it, or have your advocate read it, before signing.",
                    ),
                    Doc(
                        "Sale deed for the UDS",
                        "Transfers your share of the land to you. It must state the UDS area; check it with the " +
                            "UDS calculator in this app.",
                        "Registered at the Sub-Registrar office.",
                    ),
                    Doc(
                        "Completion certificate",
                        "Issued once the building is finished as approved. Needed for permanent electricity and " +
                            "water connections and to resell easily.",
                        "From the builder; issued by CMDA, DTCP or the local body.",
                    ),
                    Doc(
                        "NOC from the builder's lender",
                        "If the builder borrowed against the project, the lender's letter releasing your flat.",
                        "From the builder.",
                    ),
                    Doc(
                        "Fire and other clearances",
                        "Fire service NOC for buildings above 18.3 m, and environmental clearance for large projects.",
                        "From the builder.",
                    ),
                    Doc(
                        "For a resale flat",
                        "All earlier sale deeds, an EC up to today, the completion certificate, the association's " +
                            "NOC, and receipts for maintenance, property tax and electricity up to date.",
                        "From the seller and the residents' association; EC on $TNREGINET.",
                    ),
                    Doc(
                        "For a villa or your own house",
                        "The land documents for a plot, plus the approved building plan and building permit from " +
                            "the local body. To build yourself, banks give a plot plus construction loan and pay in " +
                            "stages against the engineer's progress reports.",
                        "Plan approval from DTCP, CMDA or the local body; online through the TN single window portal.",
                    ),
                    yourDocs,
                ),
            ),
            Section(
                "UDS (undivided share of land)",
                "Your share of the land under the building, in square feet. It is what remains yours if the " +
                    "building is ever rebuilt, so check it. The usual split is in proportion to each flat's super " +
                    "built-up area:\n\nUDS = total land area × your flat's super built-up area ÷ total super " +
                    "built-up area of all flats.\n\nThe more flats on the same land, the smaller each UDS. Use the " +
                    "UDS calculator in this tab.",
            ),
        ),
    ),
    Guide(
        "goldGuide", "Gold buying guide", "Karats, ways to own gold, where to buy, tax",
        "How pure gold is, the ways you can own it, what each costs, and how long to hold it.",
        listOf(
            Section(
                "Purity",
                points = listOf(
                    "24 karat (999)" to "99.9% gold. Coins, bars and digital gold. Too soft for most jewellery.",
                    "22 karat (916)" to "91.6% gold. Most jewellery in Tamil Nadu. Priced at about 0.916 × the 24K rate.",
                    "18 karat (750)" to "75% gold. Diamond and stone-set jewellery. About 0.75 × the 24K rate.",
                    "14 karat (585)" to "58.5% gold. Light and lower priced jewellery.",
                    "Hallmark" to "Gold jewellery must carry the BIS hallmark with a 6-character HUID code. Check " +
                        "the code in the BIS CARE app before you pay.",
                    "Weights" to "1 sovereign (pavun) = 8 grams. 1 tola = 11.66 grams.",
                ),
            ),
            Section(
                "Ways to own gold",
                points = listOf(
                    "Jewellery" to "Pay the gold rate, making charges (called wastage or VA in Tamil Nadu shops, " +
                        "usually 8–25%) and 3% GST. When you sell or exchange it, you get only the gold value, often " +
                        "less a deduction, so making charges are lost.",
                    "Coins and bars" to "24K, with low making charges (about 2–8%) and 3% GST. From jewellers, " +
                        "banks and the post office.",
                    "Digital gold" to "Buy from ₹1 in an app; the gold is kept in a vault by a provider such as " +
                        "MMTC-PAMP, SafeGold or Augmont. 3% GST plus a buy–sell spread of about 3–6%. It is not " +
                        "regulated by SEBI or RBI. Providers usually store it free for about 5 years; after that " +
                        "you sell it, take delivery as coins, or pay storage.",
                    "Gold ETF" to "Units traded on NSE/BSE that track the gold price, such as Gold BeES. Needs a " +
                        "demat account. No GST; expense ratio about 0.5–1% a year. Easy to sell at the market price.",
                    "Gold mutual fund" to "A fund that buys gold ETFs. No demat needed; SIPs from ₹100–500. " +
                        "Slightly higher costs than the ETF.",
                    "Sovereign Gold Bonds" to "Government bonds priced in grams of gold, paying 2.5% a year on top. " +
                        "8 years, with exit allowed after 5. No new issues since February 2024, but earlier bonds " +
                        "trade on NSE/BSE.",
                    "Jeweller's savings scheme" to "Pay a fixed amount monthly for 10–11 months; the jeweller adds " +
                        "a bonus or waives some making charges. You can only take jewellery from that jeweller, " +
                        "and the money isn't insured: it's only as safe as the jeweller.",
                ),
            ),
            Section(
                "Where to buy",
                "Examples only; Selvam has no tie-up with any of them.\n\n" +
                    "Jewellers and their savings schemes and apps: Tanishq, GRT Jewellers, Thangamayil and other " +
                    "local jewellers.\nDigital gold apps: Gullak, Aura Gold, Jar, and payment apps like Google " +
                    "Pay, PhonePe and Paytm. Check which vault provider holds your gold.\nGold ETFs, mutual funds " +
                    "and Sovereign Gold Bonds: any stockbroker or fund app (Zerodha, Groww, your bank's demat).",
            ),
            Section(
                "Holding period and tax",
                points = listOf(
                    "Jewellery, coins, digital gold" to "Long term after 24 months: 12.5% tax on the gain. Sold " +
                        "earlier: the gain is added to your income and taxed at your slab rate.",
                    "Gold ETF" to "Long term after 12 months: 12.5%. Earlier: your slab rate.",
                    "Gold mutual fund" to "Long term after 24 months: 12.5%. Units bought between April 2023 and " +
                        "March 2025 follow older rules; check before you sell.",
                    "Sovereign Gold Bonds" to "The 2.5% interest is taxed at your slab rate. The gain is tax-free " +
                        "if the RBI redeems it (at 8 years, or after 5). Sold on the exchange: 12.5% after 12 months.",
                    "Retention" to "Digital gold: storage usually free for about 5 years. Jeweller's schemes: 10–12 " +
                        "months, by law no more than a year. Sovereign Gold Bonds: 5 years before the RBI takes them back.",
                ),
            ),
            Section(
                "Silver and platinum",
                "Silver: 999 for coins and bars, 925 (sterling) for jewellery and articles. 3% GST. Silver ETFs " +
                    "and silver mutual funds work like the gold ones. Silver costs more to store and has a wider " +
                    "buy–sell gap.\n\nPlatinum: sold mostly as 950 jewellery, with 3% GST. Few shops buy it back, " +
                    "and usually below the selling rate, so treat it as jewellery more than an investment.",
            ),
        ),
    ),
)

/** The usual way builders split the land: in proportion to each flat's super built-up area. */
fun uds(landSqFt: Double, flatSba: Double, totalSba: Double): Double = landSqFt * flatSba / totalSba
