package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DevourInShadow = card("Devour in Shadow") {
    manaCost = "{B}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Destroy target creature. It can't be regenerated. You lose life equal to that creature's toughness."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.Pipeline {
            val toughness = storeNumber(DynamicAmounts.toughnessOf(t))
            run(Effects.Destroy(t, noRegenerate = true))
            // A replacement such as umbra armor can keep it in play with new toughness.
            val amount = DynamicAmounts.conditional(
                Conditions.TargetMatchesFilter(GameObjectFilter.Any.onBattlefield(), t),
                DynamicAmounts.toughnessOf(t),
                toughness.amount
            )
            run(Effects.LoseLife(amount, EffectTarget.Controller))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "46"
        artist = "Thomas M. Baxa"
        flavorText = "\"Feel the burn of the mists. Master them. They will devour your enemies.\"\n—Geth, keeper of the Vault"
        imageUri = "https://cards.scryfall.io/normal/front/9/8/98c80584-b7b5-4dcd-8a00-812b9dd9b1b9.jpg?1783944400"
    }
}
