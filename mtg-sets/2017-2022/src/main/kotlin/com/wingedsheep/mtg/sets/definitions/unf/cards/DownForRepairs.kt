package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val DownForRepairs = card("Down for Repairs") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Target opponent reveals their hand. You choose a nonland card from it. That player discards that card. Destroy up to one target Attraction that player controls. (It's put into their junkyard.)"

    spell {
        val opponent = target(Targets.Opponent)
        val attraction = target(TargetFilter.Permanent.withSubtype("Attraction").targetOpponentControls(), optional = true)
        effect = Effects.Pipeline {
            run(Effects.RevealHand(opponent))
            val opponentHand = gather(CardSource.FromZone(Zone.HAND, opponent.asPlayer))
            val toDiscard = chooseExactly(
                1, from = opponentHand, chooser = Chooser.Controller,
                filter = GameObjectFilter.Nonland,
                prompt = "Choose a nonland card to discard",
                alwaysPrompt = true, showAllCards = true
            )
            discard(toDiscard, opponent.asPlayer)
        } then Effects.Destroy(attraction)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "73"
        artist = "Igor Grechanyi"
        flavorText = "Safety twelfth."
        imageUri = "https://cards.scryfall.io/normal/front/d/a/dad23c10-3180-456f-b781-84d3893a6815.jpg?1783920585"
        ruling("2022-10-07", "If an Attraction that is not normally an Attraction (probably because it’s a copy of an Attraction) is destroyed, it will go to its owner’s graveyard as normal, not their junkyard.")
        ruling("2022-10-07", "Down for Repairs targets both the opponent and the Attraction, if any. You choose both targets if you cast the spell. If only one of those targets is legal as the spell resolves, you’ll still do as much as you can to the remaining legal target. The illegal target will be unaffected. If both targets become illegal, the spell won’t resolve and none of its effects will happen.")
    }
}
