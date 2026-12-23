package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val Carapace = card("Carapace") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature gets +0/+2.\n" +
        "Sacrifice this Aura: Regenerate enchanted creature."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = ModifyStats(0, 2)
    }

    activatedAbility {
        cost = Costs.SacrificeSelf
        effect = Effects.Regenerate(EffectTarget.EnchantedCreature)
        description = "Sacrifice this Aura: Regenerate enchanted creature."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "84a"
        artist = "Anson Maddocks"
        flavorText = "\"The tougher to crack, the sweeter the snack.\"\n—Kakra, Sea Troll"
        imageUri = "https://cards.scryfall.io/normal/front/0/7/07159586-270e-4a3e-9b21-0d74cf3e49d7.jpg?1783947281"
        ruling("2004-10-04", "This leaves the battlefield when you activate its activated ability, but the enchanted creature won't be regenerated until the ability resolves. In the intervening time, the creature will no longer have the bonus that this had been giving it. This may cause the creature to be destroyed before the regeneration shield is created.")
    }
}
