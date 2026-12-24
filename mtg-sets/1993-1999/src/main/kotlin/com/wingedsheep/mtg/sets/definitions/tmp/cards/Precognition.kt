package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource

val Precognition = card("Precognition") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, you may look at the top card of target opponent's library. If " +
        "you do, you may put that card on the bottom of that player's library."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        val t = target(Targets.Opponent)
        effect = Effects.May(Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(1, t.asPlayer))
            val toBottom = chooseUpTo(
                1,
                from = top,
                prompt = "You may put that card on the bottom of that player's library",
                selectedLabel = "Put on the bottom of their library"
            )
            toLibraryBottom(toBottom, t.asPlayer)
        }, descriptionOverride = "You may look at the top card of target opponent's library")
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "79"
        artist = "Jeff Miracola"
        flavorText = "A gleam like struggling sunlight penetrated Selenia's dark thoughts."
        imageUri = "https://cards.scryfall.io/normal/front/7/6/76a0e317-5a76-4eac-a903-b0e3f0a45873.jpg?1783946653"
    }
}
