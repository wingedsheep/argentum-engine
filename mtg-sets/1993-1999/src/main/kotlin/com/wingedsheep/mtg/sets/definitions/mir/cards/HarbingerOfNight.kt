package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val HarbingerOfNight = card("Harbinger of Night") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Spirit"
    power = 2
    toughness = 3
    oracleText = "At the beginning of your upkeep, put a -1/-1 counter on each creature."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.Pipeline {
            val creatures = gather(GameObjectFilter.Creature)
            run(Effects.AddCountersToCollection(creatures, CounterType.MINUS_ONE_MINUS_ONE))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "128"
        artist = "Tom Kyffin"
        flavorText = "Embrace the Harbinger\n—Suq'Ata expression meaning \"abandon hope\""
        imageUri = "https://cards.scryfall.io/normal/front/3/3/33124133-ed2c-4b86-a135-ac76f4fe4da5.jpg?1783947092"
    }
}
