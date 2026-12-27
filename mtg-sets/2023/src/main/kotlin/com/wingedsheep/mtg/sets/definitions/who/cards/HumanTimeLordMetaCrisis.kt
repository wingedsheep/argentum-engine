package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Supertype
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val HumanTimeLordMetaCrisis = card("Human—Time Lord Meta-Crisis") {
    colorIdentity = ""
    typeLine = "Phenomenon"
    oracleText = "When you encounter Human—Time Lord Meta-Crisis, each player chooses one or two creatures they control. Each player creates a token that's a copy of the first creature they chose, except it isn't legendary. Then each player who chose a second creature puts a number of +1/+1 counters on the token they created equal to the power of the second creature they chose. (Then planeswalk away from this phenomenon.)"

    triggeredAbility {
        trigger = VariantTriggers.encounter()
        effect = Effects.Pipeline {
            val (first, second) = forEachPlayerCollecting(Player.ActivePlayerFirst) {
                val creatures = gather(GameObjectFilter.Creature.youControl())
                val original = chooseExactly(1, creatures, prompt = "Choose a creature to copy")
                val donor = chooseUpTo(1, exclude(creatures, original), prompt = "Choose another creature for counters")
                listOf(original, donor)
            }
            forEachPlayer(Player.ActivePlayerFirst) {
                val original = filter(first, GameObjectFilter.Creature.youControl())
                val donor = filter(second, GameObjectFilter.Creature.youControl())
                ifNotEmpty(original) {
                    run(Effects.CreateTokenCopyOfTarget(original.asTarget, removedSupertypes = setOf(Supertype.LEGENDARY)))
                    ifNotEmpty(donor) {
                        run(Effects.AddCountersToCollection(
                            CollectionSlot.CreatedTokens, CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.powerSumOf(donor),
                        ))
                    }
                }
            }
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "585"
        artist = "Elizabeth Peiró"
        imageUri = "https://cards.scryfall.io/normal/front/f/5/f5def75a-f511-42e8-a652-7de4abfbd968.jpg?1783914468"
    }
}
