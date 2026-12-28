package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val StarlightSpectacular = card("Starlight Spectacular") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Parade! — At the beginning of combat on your turn, choose creatures you control one at a time until each creature you control has been chosen. Each of those creatures gets +1/+1 until end of turn for each creature chosen before it. (Places everyone! The first creature in line gets +0/+0.)"

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        effect = Effects.Pipeline {
            val creatures = gather(GameObjectFilter.Creature.youControl())
            // Finish choosing the order before any of the bonuses apply.
            val parade = forEachInCollectionAccumulating(creatures) { earlier ->
                chooseExactly(
                    1, from = exclude(creatures, earlier),
                    prompt = "Choose the next creature in the parade. Each earlier creature adds +1/+1."
                )
            }
            forEachInCollectionAccumulating(parade) { earlier ->
                run(Effects.ModifyStats(earlier.count, earlier.count, EffectTarget.IterationEntity))
                storeEntity()
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "28"
        artist = "Marco Bucci"
        imageUri = "https://cards.scryfall.io/normal/front/d/e/de25090e-dd32-4267-a661-da3083d1737a.jpg?1783920606"
        ruling("2022-10-07", "If you control more than one Starlight Spectacular, each one calculates its bonuses separately. For example, if you control three creatures and two Starlight Spectaculars, each Spectacular will give one creature +0/+0, another +1/+1 and the third +2/+2. You could choose a different order for each one though.")
        ruling("2022-10-07", "You don’t have to line up the creatures in a parade line to get the bonuses, but it would be spectacular if you did.")
    }
}
