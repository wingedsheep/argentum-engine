package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val FireWhip = card("Fire Whip") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature you control\n" +
        "Enchanted creature has \"{T}: This creature deals 1 damage to any target.\"\n" +
        "Sacrifice this Aura: It deals 1 damage to any target."

    auraTarget = TargetObject(filter = TargetFilter.CreatureYouControl)

    staticAbility {
        ability = GrantActivatedAbility(
            ability = grantedActivatedAbility {
                cost = Costs.Tap
                val recipient = target(Targets.Any)
                effect = Effects.DealDamage(1, recipient)
                description = "{T}: This creature deals 1 damage to any target."
            }
        )
    }

    activatedAbility {
        cost = Costs.SacrificeSelf
        val recipient = target(Targets.Any)
        effect = Effects.DealDamage(1, recipient)
        description = "Sacrifice this Aura: It deals 1 damage to any target."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "100"
        artist = "Jeff Miracola"
        imageUri = "https://cards.scryfall.io/normal/front/3/e/3ee194b4-f18f-4ebd-b42f-c7dfef42f22e.jpg?1783946727"
        ruling("2004-10-04", "Remember that you tap the creature as part of the cost of activating Fire Whip's granted ability. So, if you have two Fire Whips on a creature activating the first one will tap the creature, so you can't use the second one or any other ability which requires tapping the creature until you find a way to untap it.")
        ruling("2004-10-04", "Fire Whip is put into the graveyard if you lose control of the creature since the card text says it can only enchant a creature you control.")
    }
}
