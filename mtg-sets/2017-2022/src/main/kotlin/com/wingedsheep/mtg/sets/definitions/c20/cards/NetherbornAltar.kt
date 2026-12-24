package com.wingedsheep.mtg.sets.definitions.c20.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val NetherbornAltar = card("Netherborn Altar") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Artifact"
    oracleText = "{T}, Put a soul counter on this artifact: Put your commander into your hand from the command " +
        "zone. Then you lose 3 life for each soul counter on this artifact."

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.PutCounterOnSelf(CounterType.SOUL))
        effect = Effects.Pipeline {
            val commanders = gather(Zone.COMMAND, filter = GameObjectFilter.Any.commander())
            val commander = chooseExactly(1, commanders, prompt = "Put your commander into your hand")
            toHand(commander)
            run(Effects.LoseLife(DynamicAmounts.countersOnSelf(CounterType.SOUL) * 3, EffectTarget.Controller))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "45"
        artist = "Titus Lunter"
        flavorText = "It is spoken of only in whispers, visited only by the desperate."
        imageUri = "https://cards.scryfall.io/normal/front/5/4/541151af-f1a3-494f-858e-2c3fe447e036.jpg?1783931216"
        ruling("2020-04-17", "If your commander isn’t in the command zone (or if you’re not playing the Commander variant), Netherborn Altar only makes you lose life.")
        ruling("2020-04-17", "Putting a soul counter onto Netherborn Altar is part of the cost to activate its ability, and counting the number of soul counters is done as the ability resolves. Players may take actions between those times to change the number of soul counters, perhaps by removing them all so that you lose no life.")
        ruling("2020-04-17", "If you have two commanders in the command zone, Netherborn Altar’s ability puts one of your choice into your hand, not both.")
        ruling("2020-04-17", "The “commander tax” increases based on how many times a commander was cast from the command zone. Casting a commander from your hand doesn’t require that additional cost, and it doesn’t increase what the cost will be the next time you cast that commander from the command zone.")
        ruling("2020-04-17", "If Netherborn Altar leaves the battlefield while its ability is on the stack, the amount of life you lose is determined by the number of soul counters it had on it immediately before it left the battlefield.")
    }
}
