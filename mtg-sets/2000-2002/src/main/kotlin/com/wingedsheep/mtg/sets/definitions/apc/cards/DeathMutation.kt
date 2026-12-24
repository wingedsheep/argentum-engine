package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val DeathMutation = card("Death Mutation") {
    manaCost = "{6}{B}{G}"
    colorIdentity = "BG"
    typeLine = "Sorcery"
    oracleText = "Destroy target nonblack creature. It can't be regenerated. Create X 1/1 green Saproling creature " +
        "tokens, where X is that creature's mana value."

    spell {
        val t = target(TargetFilter.Creature.notColor(Color.BLACK))
        effect = Effects.Destroy(t, noRegenerate = true) then Effects.CreateToken(
            count = DynamicAmounts.manaValueOf(t), power = 1, toughness = 1,
            colors = setOf(Color.GREEN),
            creatureTypes = setOf("Saproling")
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "96"
        artist = "Carl Critchlow"
        imageUri = "https://cards.scryfall.io/normal/front/4/c/4c643d87-50bc-4380-b1d6-0a465eef5dbf.jpg?1783945336"
        ruling("2008-08-01", "If the target is illegal on resolution, the entire spell doesn’t resolve. As such, you will not put any tokens onto the battlefield.")
    }
}
