package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val ChargeAcrossTheAraba = card("Charge Across the Araba") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Instant — Arcane"
    oracleText = "Sweep — Return any number of Plains you control to their owner's hand. Creatures you control get +1/+1 until end of turn for each Plains returned this way."

    spell {
        effect = Effects.Pipeline {
            val lands = gather(CardSource.ControlledPermanents(Player.You, GameObjectFilter.Land.withSubtype("Plains")))
            val chosen = chooseAnyNumber(
                from = lands,
                prompt = "Return any number of Plains you control to their owners' hands",
                useTargetingUI = true
            )
            val returned = moveTracked(chosen, CardDestination.ToZone(Zone.HAND))
            run(Patterns.Group.modifyStatsForAll(returned.count, returned.count, GroupFilter.AllCreaturesYouControl))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "4"
        artist = "Dany Orizio"
        imageUri = "https://cards.scryfall.io/normal/front/f/e/fe3e0bd8-d80f-4cda-b381-ed185072d83c.jpg?1783944174"
    }
}
