package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AegisOfHonor = card("Aegis of Honor") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "{1}: The next time an instant or sorcery spell would deal damage to you this turn, that spell " +
        "deals that damage to its controller instead."

    activatedAbility {
        cost = Costs.Mana("{1}")
        effect = Effects.RedirectNextDamage(
            protectedTargets = listOf(EffectTarget.Controller),
            redirectTo = EffectTarget.ControllerOfDamageSource,
            sourceFilter = GameObjectFilter.InstantOrSorcery.currentlyIn(Zone.STACK)
        )
        description = "The next time an instant or sorcery spell would deal damage to you this turn, " +
            "that spell deals that damage to its controller instead."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "1"
        artist = "Ron Spears"
        imageUri = "https://cards.scryfall.io/normal/front/9/5/9561ffdb-f4dd-4b62-a2c2-933498e3a061.jpg?1783945285"
    }
}
