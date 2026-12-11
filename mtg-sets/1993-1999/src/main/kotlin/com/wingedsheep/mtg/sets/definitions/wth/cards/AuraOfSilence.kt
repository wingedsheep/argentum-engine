package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Aura of Silence — Weatherlight #7 (canonical printing)
 * {1}{W}{W}
 * Enchantment
 *
 * Artifact and enchantment spells your opponents cast cost {2} more to cast.
 * Sacrifice this enchantment: Destroy target artifact or enchantment.
 */
val AuraOfSilence = card("Aura of Silence") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Artifact and enchantment spells your opponents cast cost {2} more to cast.\n" +
        "Sacrifice this enchantment: Destroy target artifact or enchantment."

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.OpponentsCast(GameObjectFilter.ArtifactOrEnchantment),
            modification = CostModification.IncreaseGeneric(2),
        )
    }

    activatedAbility {
        cost = Costs.SacrificeSelf
        val t = target(TargetFilter.ArtifactOrEnchantment)
        effect = Effects.Destroy(t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "7"
        artist = "D. Alexander Gregory"
        imageUri = "https://cards.scryfall.io/normal/front/5/7/57e6c366-b8c7-4f66-b8e1-82dc69c0081c.jpg"
    }
}
