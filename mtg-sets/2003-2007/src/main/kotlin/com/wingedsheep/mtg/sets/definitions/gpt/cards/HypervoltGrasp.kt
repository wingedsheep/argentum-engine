package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val HypervoltGrasp = card("Hypervolt Grasp") {
    manaCost = "{2}{R}"
    colorIdentity = "UR"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature has \"{T}: This creature deals 1 damage to any target.\"\n" +
        "{1}{U}: Return this Aura to its owner's hand."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = GrantActivatedAbility(
            ability = grantedActivatedAbility {
                cost = Costs.Tap
                val recipient = target(Targets.Any)
                effect = Effects.DealDamage(1, recipient)
            }
        )
    }

    activatedAbility {
        cost = Costs.Mana("{1}{U}")
        effect = Effects.ReturnToHand(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "67"
        artist = "Mark Romanoski"
        flavorText = "Zap on. Zap off."
        imageUri = "https://cards.scryfall.io/normal/front/f/d/fdaa3c6e-1f8a-4580-8e03-e670f50ab958.jpg"
    }
}
