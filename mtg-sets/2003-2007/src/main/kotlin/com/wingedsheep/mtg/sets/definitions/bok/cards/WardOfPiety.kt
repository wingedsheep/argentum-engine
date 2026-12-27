package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val WardOfPiety = card("Ward of Piety") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "{1}{W}: The next 1 damage that would be dealt to enchanted creature this turn is dealt to any target instead."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    activatedAbility {
        cost = Costs.Mana("{1}{W}")
        val t = target(Targets.Any)
        effect = Effects.RedirectNextDamage(listOf(EffectTarget.EnchantedCreature), t, 1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "28"
        artist = "Greg Hildebrandt"
        flavorText = "Reluctant to strike at the kami directly, some kitsune trained in more passive fighting techniques."
        imageUri = "https://cards.scryfall.io/normal/front/7/3/73acef0c-34b1-4e04-8569-4f8d754585df.jpg?1783944210"
        ruling("2005-02-01", "Redirected damage retains its information. For example, your opponent attacks you with Slith Firewalker (which reads, in part, “Whenever Slith Firewalker deals combat damage to a player, put a +1/+1 counter on it.”) and you block with a creature enchanted with Ward of Piety. If you activate Ward of Piety, targeting your opponent, the Slith’s ability triggers during the combat damage step and it gets a +1/+1 counter. It’s still combat damage.")
    }
}
