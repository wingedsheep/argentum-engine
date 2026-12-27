package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.withSubtypeFromVariable
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val Littjara = card("Littjara") {
    colorIdentity = ""
    typeLine = "Plane — Kaldheim"
    oracleText = "When you planeswalk to Littjara and at the beginning of your upkeep, create a 2/2 blue Shapeshifter creature token with changeling. (It is every creature type.)\nWhenever chaos ensues, choose a creature type. Put a +1/+1 counter on each creature you control of that type."

    triggeredAbility {
        trigger = VariantTriggers.planeswalkTo()
        effect = Effects.CreateToken(
            2, 2, setOf(Color.BLUE), setOf("Shapeshifter"), setOf(Keyword.CHANGELING),
            imageUri = "https://cards.scryfall.io/normal/front/a/b/ab451fcc-15c9-4c19-9624-af0af741bba6.jpg?1783916652"
        )
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.CreateToken(
            2, 2, setOf(Color.BLUE), setOf("Shapeshifter"), setOf(Keyword.CHANGELING),
            imageUri = "https://cards.scryfall.io/normal/front/a/b/ab451fcc-15c9-4c19-9624-af0af741bba6.jpg?1783916652"
        )
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        effect = Effects.Pipeline {
            val type = noteCreatureType()
            val chosen = gather(GameObjectFilter.Creature.youControl().withSubtypeFromVariable(type))
            run(Effects.AddCountersToCollection(chosen, CounterType.PLUS_ONE_PLUS_ONE))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "56"
        artist = "Jonas De Ro"
        imageUri = "https://cards.scryfall.io/normal/front/2/a/2a098e3b-00e7-48d5-bc0d-f153e7cc5dfd.jpg?1783917269"
        ruling("2023-04-14", "If an effect causes a creature with changeling to lose all abilities, it will remain all creature types, even though it will no longer have changeling. This is because changeling applies before the effect that removes it.")
    }
}
