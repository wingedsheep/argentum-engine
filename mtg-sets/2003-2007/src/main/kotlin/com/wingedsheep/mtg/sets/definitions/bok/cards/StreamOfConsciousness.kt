package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val StreamOfConsciousness = card("Stream of Consciousness") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Instant — Arcane"
    oracleText = "Target player shuffles up to four target cards from their graveyard into their library."

    spell {
        val player = target(Targets.Player)
        val cards = targets(
            TargetFilter(GameObjectFilter.Any.ownedByTargetPlayer(), zone = Zone.GRAVEYARD),
            count = 4,
            optional = true,
        )
        effect = Effects.If(
            Conditions.TargetIsPlayer(0),
            Effects.ForEachTargetOf(cards, Effects.Move(EffectTarget.IterationEntity, Zone.LIBRARY)) then
                Effects.ShuffleLibrary(player),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "53"
        artist = "John Avon"
        flavorText = "\"All things return to their beginnings. The waters that spill across the Kamitaki Falls flow to sea, only to be returned to her as the rain that joins the mighty river.\"\n—Dosan the Falling Leaf"
        imageUri = "https://cards.scryfall.io/normal/front/4/9/499be0ce-928b-496f-9d81-4ef39752377c.jpg?1783944202"
        ruling("2018-12-07", "Stream of Consciousness can’t be one of the target cards you shuffle into your library.")
        ruling("2018-12-07", "You may target zero cards in any graveyard and have a target player simply shuffle their library.")
        ruling("2018-12-07", "If you target any cards in a graveyard and those cards all become illegal targets, the target player simply shuffles their library.")
        ruling("2018-12-07", "You choose the target cards; the target player doesn’t. They may offer suggestions.")
    }
}
