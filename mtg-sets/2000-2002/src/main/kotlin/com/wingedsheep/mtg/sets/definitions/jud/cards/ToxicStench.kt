package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ToxicStench = card("Toxic Stench") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Target nonblack creature gets -1/-1 until end of turn.\n" +
        "Threshold — If there are seven or more cards in your graveyard, instead destroy that creature. It can't be regenerated."

    spell {
        val creature = target(TargetFilter.Creature.notColor(Color.BLACK))
        effect = Effects.If(
            condition = Conditions.CardsInGraveyardAtLeast(7),
            then = Effects.Destroy(creature, noRegenerate = true),
            otherwise = Effects.ModifyStats(-1, -1, creature),
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "74"
        artist = "Bradley Williams"
        imageUri = "https://cards.scryfall.io/normal/front/8/c/8c4d1f59-0dba-4b83-8386-ae564fb4b771.jpg"
    }
}
