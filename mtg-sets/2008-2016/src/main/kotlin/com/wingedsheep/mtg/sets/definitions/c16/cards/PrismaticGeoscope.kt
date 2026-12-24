package com.wingedsheep.mtg.sets.definitions.c16.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.TimingRule

val PrismaticGeoscope = card("Prismatic Geoscope") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "This artifact enters tapped.\n" +
        "Domain — {T}: Add X mana in any combination of colors, where X is the number of basic land types " +
        "among lands you control."

    replacementEffect(EntersTapped())

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddManaInAnyCombination(DynamicAmounts.domain())
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "55"
        artist = "Steven Belledin"
        imageUri = "https://cards.scryfall.io/normal/front/0/2/02a992ad-8f34-41c5-b66e-d4ca659d0e27.jpg?1783937080"
        ruling("2016-11-08", "You can activate Prismatic Geoscope's mana ability if you have no basic land types among lands you control, but it won't produce any mana.")
        ruling("2016-11-08", "The colors of mana that Prismatic Geoscope can produce aren't related to the specific basic land types among lands you control. For example, if you control a Plains and an Island, you can activate Prismatic Geoscope's ability to add {R}{G}.")
        ruling("2016-11-08", "To determine the number of basic land types among lands you control, look for the Plains, Island, Swamp, Mountain, and Forest subtypes among the lands you control. Count each subtype that appears one or more times toward the number of basic land types among lands you control. This number can't exceed five.")
        ruling("2016-11-08", "How many lands you control of a particular basic land type is irrelevant to a domain ability, as long as that number is greater than zero. As far as domain is concerned, ten Forests are the same as one Forest.")
        ruling("2016-11-08", "Prismatic Geoscope can't produce colorless mana.")
        ruling("2016-11-08", "Most nonbasic lands don't have basic land types, even if they produce colored mana. For example, Caves of Koilos is neither a Plains nor a Swamp.")
        ruling("2016-11-08", "Some nonbasic lands do have basic land types. Domain abilities don't count the number of lands you control—they count the number of basic land types among lands you control, even if that means checking the same land twice. For example, if you control a Tundra, a Blood Crypt, and a Forest, you'll have a Plains, Island, Swamp, Mountain, and Forest among the lands you control. Your domain abilities will be maxed out.")
    }
}
