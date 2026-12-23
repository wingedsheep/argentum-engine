package com.wingedsheep.mtg.sets.definitions.c18.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val WhiptongueHydra = card("Whiptongue Hydra") {
    manaCost = "{5}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Lizard Hydra"
    power = 4
    toughness = 4
    oracleText = "Reach\n" +
        "When this creature enters, destroy all creatures with flying. Put a +1/+1 counter on this " +
        "creature for each creature destroyed this way."

    keywords(Keyword.REACH)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val destroyed = runStoringCollection {
                Effects.DestroyAll(GameObjectFilter.Creature.withKeyword(Keyword.FLYING), storeDestroyedAs = it)
            }
            run(Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, destroyed.count, EffectTarget.Self))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "36"
        artist = "Tomasz Jedruszek"
        flavorText = "\"Where'd all the birds go?\"\n—Kaldrin, jungle sightseer"
        imageUri = "https://cards.scryfall.io/normal/front/0/0/0005c844-787c-4f0c-8d25-85cec151642b.jpg?1783934331"
        ruling("2018-07-13", "If a creature with flying would be destroyed, but an Aura with the umbra armor ability is destroyed instead, Whiptongue Hydra won't count that creature or that Aura as a \"creature destroyed this way.\"")
        ruling("2018-07-13", "A creature with indestructible or a creature that regenerates won't count as having been \"destroyed this way.\"")
    }
}
