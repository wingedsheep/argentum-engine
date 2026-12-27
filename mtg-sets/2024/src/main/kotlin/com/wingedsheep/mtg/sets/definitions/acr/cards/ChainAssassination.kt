package com.wingedsheep.mtg.sets.definitions.acr.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.freerunning
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ChainAssassination = card("Chain Assassination") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Freerunning {1}{B} (You may cast this spell for its freerunning cost if you dealt combat damage to a player this turn with an Assassin or commander.)\n" +
        "Destroy target creature. If another creature died this turn, draw a card."

    freerunning("{1}{B}")

    spell {
        val creature = target(TargetFilter.Creature)
        // Check for a previous death before destroying this target.
        effect = Effects.If(
            Conditions.CreatureDiedThisTurn,
            Effects.Destroy(creature) then Effects.DrawCards(1),
            Effects.Destroy(creature)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "23"
        artist = "Filipe Pagliuso"
        flavorText = "\"Who needs stealth when there's no one left to raise the alarm?\"\n—Jacob Frye"
        imageUri = "https://cards.scryfall.io/normal/front/d/4/d4bcd9c9-5957-48ee-9c12-f659c5fd07d0.jpg?1783910981"
        ruling("2024-07-05", "Once an Assassin creature or commander you control deals combat damage to a player in a turn, you can cast spells for their freerunning costs for the rest of that turn. It doesn’t matter what happens to that Assassin or commander after that.")
        ruling("2024-07-05", "If the target creature is a legal target but isn’t destroyed, most likely because it has indestructible, you’ll still draw a card if another creature died this turn.")
        ruling("2024-07-05", "If the target creature is an illegal target by the time Chain Assassination tries to resolve, it won’t resolve and none of its effects will happen. You won’t draw a card even if another creature has died this turn.")
    }
}
