package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val PlowThroughReito = card("Plow Through Reito") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Instant — Arcane"
    oracleText = "Sweep — Return any number of Plains you control to their owner's hand. Target creature gets +1/+1 until end of turn for each Plains returned this way."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.Pipeline {
            val lands = gather(CardSource.ControlledPermanents(Player.You, GameObjectFilter.Land.withSubtype("Plains")))
            val chosen = chooseAnyNumber(
                from = lands,
                prompt = "Return any number of Plains you control to their owners' hands",
                useTargetingUI = true
            )
            val returned = moveTracked(chosen, CardDestination.ToZone(Zone.HAND))
            run(Effects.ModifyStats(returned.count, returned.count, t))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "22"
        artist = "Ron Spencer"
        flavorText = "The paths of the kami crisscrossed Kamigawa like scars left by a maddened surgeon."
        imageUri = "https://cards.scryfall.io/normal/front/1/1/11e78f75-bf58-4c61-9654-c5d355b5e526.jpg?1783944168"
    }
}
