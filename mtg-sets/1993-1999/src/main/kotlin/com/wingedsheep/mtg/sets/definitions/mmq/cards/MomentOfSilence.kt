package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.TurnPart
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val MomentOfSilence = card("Moment of Silence") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Target player skips their next combat phase this turn."

    spell {
        val t = target(Targets.Player)
        effect = Effects.SkipNextStepOrPhaseThisTurn(TurnPart.COMBAT_PHASE, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "28"
        artist = "Christopher Moeller"
        flavorText = "The silence commemorates not those who've died, but those about to."
        imageUri = "https://cards.scryfall.io/normal/front/3/f/3f50b5f5-8dac-4785-b1af-a0bd64ce7a92.jpg?1783945978"
        ruling("2004-10-04", "The player skips their next combat phase this turn (if any). If they manage to have two combat phases, then only their next one combat phase is skipped.")
        ruling("2004-10-04", "It must be used before the combat phase starts or it has no effect.")
        ruling("2004-10-04", "If cast on a player when it is not their turn, it has no effect.")
    }
}
