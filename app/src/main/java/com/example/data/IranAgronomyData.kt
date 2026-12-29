package com.example.data

object IranAgronomyData {

    val cropGuides: Map<CropType, CropGuideData> = mapOf(
        CropType.POTATO to CropGuideData(
            cropType = CropType.POTATO,
            headline = "Stacked Hilling Towers",
            summary = "Potatoes deliver the highest fresh calories per square meter and keep 6–9 months in a cool dark corner without electricity.",
            targetSpacing = "6–8 seed pieces per 80×60 cm crate (20 cm apart)",
            soilDepth = "Start 15 cm, add layers up to 80–95 cm (4 tiers)",
            waterRule = "Priority 1 in drought. Keep soil damp like a wrung sponge via dawn drip.",
            storageTip = "Cure tubers 10 days in shade, brush off dirt (do not wash), store in dark slatted boxes at 8–12°C.",
            iranVarietyNote = "Best choices: Agria, Marfona, Jelly, or firm yellow local seed potatoes. Never use sprout-inhibited supermarket tubers.",
            steps = listOf(
                CropGuideStep(1, "Build drained base box on bricks", "Place the first slatted crate (80×60×22 cm) on two clay bricks so air moves underneath and excess water exits quickly.", "Line sides with cardboard/burlap, leave bottom slats open."),
                CropGuideStep(2, "Plant chitted seed potatoes", "Add 15 cm of loose loam + compost. Place 6–8 sprouted tubers (cut pieces with 2 eyes each) facing up and cover with 8 cm soil.", "Dust cut tubers with wood ash to stop rot."),
                CropGuideStep(3, "Stack & hill upward (Tier 2 → 4)", "Wait until green shoots reach 20–25 cm tall. Snap the next wooden frame on top and bury lower stems with loose compost/straw.", "Always leave the top 10 cm of leaves exposed to sunlight."),
                CropGuideStep(4, "Shield heat & mulch heavily", "Top with 8 cm dry straw or dead leaves. When soil climbs over 28°C in summer, shade cloth prevents tubers from halting growth.", "Buried 2L bottle drip saves up to 50% water."),
                CropGuideStep(5, "Stop watering & dismantle to harvest", "When vines yellow and fall (~95 days), stop water for 10 days so skins toughen. Lift off tiers one by one.", "Rotate Beans next to fix nitrogen and break blight.")
            ),
            commonMistakes = listOf(
                "Using heavy pure clay soil — mix sand & straw or tubers rot.",
                "Leaving potatoes exposed to sunlight — green skins are toxic.",
                "Overwatering once leaves start yellowing — causes storage rot."
            )
        ),
        CropType.ONION to CropGuideData(
            cropType = CropType.ONION,
            headline = "Multi-Tier Shallow Onion Racks",
            summary = "Onions pack 40+ bulbs into a single shallow box, repel garden pests near tomatoes, and dry into 8–10 month shelf-stable food.",
            targetSpacing = "10×10 cm tight grid (~38–42 bulbs per 80×60 cm tray)",
            soilDepth = "18–22 cm per tray (shallow roots save soil!)",
            waterRule = "Priority 2. Steady light moisture while leafy; stop water when necks bend.",
            storageTip = "Dry in warm breezy shade for 2 weeks until skins crackle paper-dry. Hang braided ropes from shaded ceiling hooks.",
            iranVarietyNote = "Match day-length: Azarshahr Red (north/west), Tarom & Dorcheh (central), Ramhormoz & short-day whites (south).",
            steps = listOf(
                CropGuideStep(1, "Step your tiers like stairs", "Mount 3–4 shallow trays (20 cm deep) in a staggered stair-step angle so every bulb catches morning sun.", "1 stacked rack holds ~150 bulbs in under 0.6 m²."),
                CropGuideStep(2, "Prepare loose phosphorus-rich mix", "Mix 50% sifted soil, 25% fine aged compost, 25% coarse river sand + a handful of wood ash.", "Avoid fresh high-nitrogen manure before bulbing."),
                CropGuideStep(3, "Plant sets shallow", "Push onion sets only 2–3 cm deep so bulb shoulders rise above soil as they swell. Alternate rows for green scallions.", "Harvesting green tops early multiplies edible output."),
                CropGuideStep(4, "Cut off flower stalks fast", "During heat stress onions may bolt. Pinch off flower shoots immediately so energy stays in the bulb.", "Use bolted onions fresh the same week."),
                CropGuideStep(5, "Dry-cure for winter rations", "Once 70% of tops fall over, halt watering completely. Harvest dry and cure thoroughly before hanging.", "1 rack yields 14–16 kg/cycle with zero refrigeration.")
            ),
            commonMistakes = listOf(
                "Burying onion bulbs too deeply — stops swelling and encourages rot.",
                "Stacking trays flat with zero side gap — shades lower tiers.",
                "Watering late in summer — bulbs turn mushy in winter storage."
            )
        ),
        CropType.TOMATO to CropGuideData(
            cropType = CropType.TOMATO,
            headline = "Vertical Trellis Tomato Towers",
            summary = "Indeterminate climbing tomatoes turn 0.6 m² of floor into a 2.5 m wall of Vitamin C, lycopene, and homemade rob-e gojeh paste.",
            targetSpacing = "3 plants per deep base box, trained up vertical strings",
            soilDepth = "35–42 cm deep rich box (double-crate base)",
            waterRule = "Priority 3 (highest water demand). Deep dawn base watering; never splash leaves.",
            storageTip = "Sun-dry halves under mesh screen OR simmer into thick salted rob-e gojeh paste sealed with a thin oil layer.",
            iranVarietyNote = "Choose indeterminate paste/plum types (Roma-style, local heirloom Gojeh) for high solid content and steady fruiting.",
            steps = listOf(
                CropGuideStep(1, "Combine 2 crates into a deep root box", "Screw two 20 cm wooden crates solidly together (40 cm deep) lined with burlap so roots stay cool.", "Add a buried 2L soda bottle for sub-watering."),
                CropGuideStep(2, "Bury stems deep & add trellis poles", "Strip lower leaves and bury 2/3 of each stem for extra roots. Anchor 2.2 m bamboo/steel poles on corners.", "Plant basil or garlic along the sunny rim."),
                CropGuideStep(3, "Prune suckers weekly", "Pinch out diagonal side-shoots between main stem and branch so plants stay airy and focus on fruit.", "Keep 1–2 main stems per plant for mass yield."),
                CropGuideStep(4, "Stop blossom drop & end rot", "Steady moisture prevents black bottoms (calcium uptake). Hang 35% shade cloth during July–August highs >36°C.", "Mix crushed eggshells into base soil for calcium."),
                CropGuideStep(5, "Preserve surplus before frost", "Pick ripe clusters every 2 days. Cook extra kg into concentrated rob-e gojeh or slice thin to sun-dry.", "5 kg fresh tomatoes ≈ 1 kg shelf-stable paste.")
            ),
            commonMistakes = listOf(
                "Letting bushes sprawl in shade — causes spider mites & rot.",
                "Irregular dry-to-flood watering — cracks skins & causes end rot.",
                "Planting tomatoes right after potatoes (shared blight family)."
            )
        ),
        CropType.BEANS to CropGuideData(
            cropType = CropType.BEANS,
            headline = "High-Protein Climbing Beans (Lubia)",
            summary = "CRITICAL FAMINE UPGRADE: Dried beans pack ~3,400 kcal/kg + 22% plant protein, store 2+ years dry, require LOW water, and recharge exhausted soil with nitrogen!",
            targetSpacing = "12–16 seeds per box trained vertically up strings/fence",
            soilDepth = "22–28 cm deep (needs far less depth than potatoes)",
            waterRule = "Priority 1 in drought! Deep water once sprouting, then moderate during pod set.",
            storageTip = "Leave pods on vines until brown & rattling. Shell, sun-dry 3 days, store in sealed glass jars with a pinch of dry ash/bay leaf against weevils.",
            iranVarietyNote = "Best choices: Lubia Chiti (pinto), Lubia Ghermez (red kidney), Lubia Cheshm-Bolboli (black-eyed pea — extreme Iran heat tolerance!).",
            steps = listOf(
                CropGuideStep(1, "Plant after potatoes or tomatoes", "Use spent potato/tomato soil directly — beans need almost zero fertilizer and naturally fix nitrogen for the next crop.", "Skip fresh manure or vines grow leaves without pods."),
                CropGuideStep(2, "Sow direct, never transplant", "Push bean seeds 3 cm deep along trellis edges after soil warms past 16°C (late Farvardin–Ordibehesht).", "Black-eyed peas thrive even at 40°C summer heat!"),
                CropGuideStep(3, "Train upward on vertical net", "Use cheap twine or courtyard walls so a single 0.5 m² box climbs 2.2 m vertically for triple harvest.", "Harvest green pods early OR leave for dry protein."),
                CropGuideStep(4, "Keep pod filling steady", "Once flowers appear, keep mulch moist every 2–3 days. Dry heat stress during flowering drops pods.", "Shade cloth 35% protects blooms in peak Mordad."),
                CropGuideStep(5, "Dry completely for 2-year rations", "Stop water when 80% of pods turn straw-yellow. Pick dry, freeze 48 hrs if power available to kill any beetle eggs.", "Every 1 kg dry beans replaces ~3.5 kg fresh veg calories!")
            ),
            commonMistakes = listOf(
                "Adding heavy nitrogen fertilizer — yields lush leaves but few beans.",
                "Storing beans before they dent hard under a thumbnail — causes mold.",
                "Skipping trellis support — sprawled beans lose 50% yield."
            )
        ),
        CropType.SQUASH to CropGuideData(
            cropType = CropType.SQUASH,
            headline = "Vertical Winter Squash (Kadu-tanbal)",
            summary = "Dense beta-carotene & starchy carbs that climb over walkways and walls — one vine yields 10–18 kg and stores whole 6–8 months without canning.",
            targetSpacing = "2 plants per deep corner box, vines trained over trellis arch",
            soilDepth = "30–35 cm deep rich soil + thick mulch",
            waterRule = "Priority 2. Wide leaves shade soil and cut evaporation across neighboring stacks!",
            storageTip = "Harvest when rind resists a fingernail dent. Cure 10 days in dry sun, wipe clean, store on dry wooden shelves off cold concrete.",
            iranVarietyNote = "Local Iranian Kadu-tanbal, Butternut, or Kabocha varieties thrive in sunny courtyards and tolerate dry wind well.",
            steps = listOf(
                CropGuideStep(1, "Place at sunny courtyard corners", "Position squash boxes at row ends so vines arch OVER the 70 cm walking aisles or shade-net frame without crowding potatoes.", "Turns dead air space above walkways into food!"),
                CropGuideStep(2, "Enrich root base with compost", "Squash are heavy feeders: blend 40% aged compost or manure with 60% loam in a double-deep corner crate.", "Also save roasted seeds — high-fat survival calories!"),
                CropGuideStep(3, "Sling heavy fruit in old cloth", "As pumpkins swell on vertical trellises, cradle each fruit in an old cotton sock or t-shirt tied to the top frame.", "Prevents heavy squash from snapping vines."),
                CropGuideStep(4, "Water deep at the base only", "Pour water directly into a buried clay/plastic bottle at the root base so leaves stay dry against powdery mildew.", "Mulch top heavily with dry leaves/straw."),
                CropGuideStep(5, "Cure rind hard for winter", "Cut with a 4 cm woody stem attached (never snap stem off). Sun-cure 10 days before storing indoors.", "Whole unblemished squash last from Azar to Farvardin.")
            ),
            commonMistakes = listOf(
                "Breaking off the stem at harvest — opens rot entry immediately.",
                "Crowding vines on the floor instead of going vertical over aisles.",
                "Wetting leaves late in evening — triggers white powdery mildew."
            )
        )
    )

    val droughtEmergencyRules: List<Pair<String, String>> = listOf(
        "Tier 1 — Protect First (Potatoes & Beans)" to "During severe water cuts, route 65% of remaining water to Potatoes and Dried Beans. They deliver the highest kcal and protein per liter.",
        "Tier 2 — Half-Water Survival (Onions & Squash)" to "Water every 3–4 days only under 8 cm straw mulch. Onions tolerate mild drought once established.",
        "Tier 3 — Pause or Salvage (Tomatoes)" to "Tomatoes drink double the water of beans. In extreme drought, pinch new flowers so plants ripen existing green fruit and avoid losing the whole harvest.",
        "Emergency Greywater & Sub-Irrigation" to "Reuse clean kitchen vegetable-rinse water (no bleach/harsh soap). Pour directly into buried punctured 2L bottles to cut evaporation loss by 55%."
    )

    val materialsFor50m2: List<MaterialItem> = listOf(
        MaterialItem("Slatted wooden boxes (80×60×22 cm)", "105–112 crates (28 stacks)", "Free scrap pallets, market fruit crates (jabeh miveh), or sturdy plastic bins."),
        MaterialItem("Support bricks / cinder blocks", "56–60 bricks (2 per stack)", "Flat courtyard stones, broken concrete tiles, or scrap timber beams."),
        MaterialItem("Breathable liner sheets", "~65 m²", "Heavy brown cardboard boxes, old jute grain sacks (guni), or woven rice bags."),
        MaterialItem("Vertical poles & twine (tomato/bean/squash)", "24 poles (2.2 m) + 2 rolls twine", "Bamboo stakes, dried poplar branches, or rebar rods with cloth strips."),
        MaterialItem("Gravity drip irrigation & tank", "1× 200L drum + 45 m 16mm hose", "Elevated barrel + punctured 2L soda bottles buried neck-down beside roots."),
        MaterialItem("Shade cloth (tur/shade net 35–40%)", "45–50 m² overhead canopy", "Old white cotton bedsheets, reed mats (hasir), or woven burlap strips.")
    )

    val diySoilRecipe: List<SoilLayer> = listOf(
        SoilLayer(50, "Local loamy topsoil / garden earth", "Provides mineral structure and weight so tall stacks stay anchored."),
        SoilLayer(30, "Aged compost or sheep/cow manure", "Slow-release nutrients & organic matter; holds scarce water like a sponge."),
        SoilLayer(15, "Coarse river sand or shredded cardboard", "Prevents compaction so potato tubers & onion bulbs expand effortlessly."),
        SoilLayer(5, "Crushed dry leaves, eggshells & wood ash", "Adds potassium, calcium, and trace minerals for fruit & roots.")
    )

    val defaultSeasonalTips: List<Pair<String, String>> = listOf(
        "Farvardin–Ordibehesht (Mar–May)" to "Prime spring planting in Central & West Iran. Fill Tier 1–2 of potato towers, sow beans/squash & transplant tomatoes.",
        "Khordad–Mordad (May–Aug)" to "Raise 35–40% shade cloth! Deep water at 05:30–07:00 AM, mulch 8 cm straw, prune tomato suckers & sling squash.",
        "Shahrivar–Mehr (Aug–Oct)" to "Harvest spring potatoes, dry beans & cure onions. Make rob-e gojeh paste. Plant fast autumn onion sets & Southern potatoes.",
        "Aban–Esfand (Oct–Mar)" to "In Caspian & South Iran keep growing cool-season potatoes/onions. Elsewhere compost spent soil & repair wooden crates."
    )
}
