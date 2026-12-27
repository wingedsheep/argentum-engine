package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.evolve
import com.wingedsheep.sdk.model.Rarity

val GluttonousSlug = card("Gluttonous Slug") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Slug Horror"
    power = 0
    toughness = 3
    oracleText = "Menace\n" +
        "Evolve (Whenever a creature you control enters, if that creature has greater power or toughness than this creature, put a +1/+1 counter on this creature.)"

    keywords(Keyword.MENACE)
    evolve()

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "93"
        artist = "Greg Staples"
        flavorText = "No amount of salt will save you."
        imageUri = "https://cards.scryfall.io/normal/front/9/5/9514ce0d-8d61-4cce-b2ad-8f417869d04e.jpg?1783933126"
        ruling("2019-06-14", "When comparing the characteristics of the two creatures for evolve, you always compare power to power and toughness to toughness.")
        ruling("2019-06-14", "If multiple creatures enter the battlefield at the same time, evolve may trigger multiple times, although the comparison will take place each time one of those abilities tries to resolve. For example, if you control a 0/3 creature with evolve and two 1/1 creatures enter the battlefield, evolve will trigger twice. The first ability will resolve and put a +1/+1 counter on the creature with evolve. When the second ability tries to resolve, neither the power nor the toughness of the new creature is greater than that of the creature with evolve, so that ability does nothing.")
        ruling("2019-06-14", "If evolve triggers, the comparison will happen again when the ability tries to resolve. If neither characteristic of the new creature is greater, the ability will do nothing. If the creature that entered the battlefield leaves the battlefield before evolve resolves, use its last known power and toughness to determine whether the creature with evolve gets a +1/+1 counter.")
        ruling("2019-06-14", "Whenever a creature enters the battlefield under your control, check its power and toughness against the power and toughness of the creature with evolve. If neither characteristic of the new creature is greater, evolve won’t trigger at all.")
    }
}
