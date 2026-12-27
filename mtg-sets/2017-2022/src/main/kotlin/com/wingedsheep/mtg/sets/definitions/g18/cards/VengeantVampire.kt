package com.wingedsheep.mtg.sets.definitions.g18.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val VengeantVampire = card("Vengeant Vampire") {
    manaCost = "{4}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Vampire"
    power = 4
    toughness = 4
    oracleText = "Lifelink\n" +
        "When this creature dies, destroy target creature an opponent controls and you gain 4 life."

    keywords(Keyword.LIFELINK)

    triggeredAbility {
        trigger = Triggers.self.dies()
        val t = target(TargetFilter.CreatureOpponentControls)
        effect = Effects.Destroy(t) then Effects.GainLife(4)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "GP3"
        artist = "Mitchell Malloy"
        flavorText = "\"Those who stood in my path now lay behind me.\""
        imageUri = "https://cards.scryfall.io/normal/front/7/d/7dbd00dc-0d61-4960-8bc4-1b6ba34fc599.jpg?1783933995"
    }
}
