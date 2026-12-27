package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BakuAltar = card("Baku Altar") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Whenever you cast a Spirit or Arcane spell, you may put a ki counter on this artifact.\n" +
        "{2}, {T}, Remove a ki counter from this artifact: Create a 1/1 colorless Spirit creature token."

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withAnySubtype("Spirit", "Arcane"))
        effect = Effects.May(Effects.AddCounters(CounterType.KI, 1, EffectTarget.Self))
    }

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{2}"), Costs.Tap, Costs.RemoveCounterFromSelf(CounterType.KI)
        )
        effect = Effects.CreateToken(
            power = 1,
            toughness = 1,
            creatureTypes = setOf("Spirit"),
            imageUri = "https://cards.scryfall.io/normal/front/0/8/082c3bad-3fea-4c3f-8263-4b16139bb32a.jpg?1783937532"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "152"
        artist = "Edward P. Beard, Jr."
        imageUri = "https://cards.scryfall.io/normal/front/8/1/81e1dbb8-3df8-4e7e-b74b-baab7d6f97c1.jpg?1783944178"
    }
}
