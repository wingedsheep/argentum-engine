package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.SetBasePowerToughnessDynamicStatic
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SaprolingBurst = card("Saproling Burst") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Fading 7 (This enchantment enters with seven fade counters on it. At the beginning of your " +
        "upkeep, remove a fade counter from it. If you can't, sacrifice it.)\n" +
        "Remove a fade counter from this enchantment: Create a green Saproling creature token. It has " +
        "\"This token's power and toughness are each equal to the number of fade counters on Saproling " +
        "Burst.\"\n" +
        "When this enchantment leaves the battlefield, destroy all tokens created with this enchantment. " +
        "They can't be regenerated."

    keywordAbility(KeywordAbility.fading(7))

    val size = DynamicAmounts.countersOn(EffectTarget.TokenCreator, CounterType.FADE)

    activatedAbility {
        cost = Costs.RemoveCounterFromSelf(CounterType.FADE)
        effect = Effects.CreateToken(
            power = 0, toughness = 0,
            colors = setOf(Color.GREEN),
            creatureTypes = setOf("Saproling"),
            stampCreator = true,
            staticAbilities = listOf(
                SetBasePowerToughnessDynamicStatic(size, size, filter = GroupFilter.source())
            )
        )
    }

    triggeredAbility {
        trigger = Triggers.self.leaves()
        effect = Effects.DestroyAll(GameObjectFilter.Permanent.createdBySource(), noRegenerate = true)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "113"
        artist = "Carl Critchlow"
        imageUri = "https://cards.scryfall.io/normal/front/d/e/de3a293d-08d8-49e4-b0fa-91afa0a5591d.jpg?1783945813"
        ruling("2004-10-04", "Each token knows which Saproling Burst it came from.")
    }
}
