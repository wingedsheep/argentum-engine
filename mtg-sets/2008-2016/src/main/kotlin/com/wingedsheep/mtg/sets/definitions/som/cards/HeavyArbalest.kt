package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.GrantKeyword

/**
 * Heavy Arbalest
 * {3}
 * Artifact — Equipment
 * Equipped creature doesn't untap during its controller's untap step.
 * Equipped creature has "{T}: This creature deals 2 damage to any target."
 * Equip {4}
 */
val HeavyArbalest = card("Heavy Arbalest") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature doesn't untap during its controller's untap step.\n" +
        "Equipped creature has \"{T}: This creature deals 2 damage to any target.\"\n" +
        "Equip {4}"

    staticAbility {
        ability = GrantKeyword(AbilityFlag.DOESNT_UNTAP.name)
    }

    staticAbility {
        ability = GrantActivatedAbility(
            ability = grantedActivatedAbility {
                cost = Costs.Tap
                val anyTarget = target(Targets.Any)
                effect = Effects.DealDamage(2, anyTarget)
            }
        )
    }

    equipAbility("{4}")

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "164"
        artist = "David Rapoza"
        imageUri = "https://cards.scryfall.io/normal/front/5/7/5737246f-1292-4af6-aecf-8f161f5300cb.jpg?1783941708"
    }
}
