package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ShimmeringEfreet = card("Shimmering Efreet") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Efreet"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "Phasing (This phases in or out before you untap during each of your untap steps. While it's " +
        "phased out, it's treated as though it doesn't exist.)\n" +
        "Whenever this creature phases in, target creature phases out. (It phases in before its controller " +
        "untaps during their next untap step.)"

    keywords(Keyword.FLYING, Keyword.PHASING)

    triggeredAbility {
        trigger = Triggers.self.phasesIn()
        val creature = target(TargetFilter.Creature)
        effect = Effects.PhaseOut(creature)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "42"
        artist = "Thomas Gianni"
        flavorText = "Life or death: which is the illusion?\"\n—Naimah, Femeref philosopher"
        imageUri = "https://cards.scryfall.io/normal/front/2/3/23c5704f-5856-4422-9d82-14558dbe1434.jpg?1783946998"
        ruling("2004-10-04", "If it phases in and no other creatures are on the battlefield, it will phase itself back out.")
        ruling("2004-10-04", "If two of these phase in, they can both target the same creature and have just that one creature phase out.")
    }
}
