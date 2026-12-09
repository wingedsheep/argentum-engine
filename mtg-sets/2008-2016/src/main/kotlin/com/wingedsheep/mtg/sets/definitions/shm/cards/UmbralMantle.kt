package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Umbral Mantle
 * {3}
 * Artifact — Equipment
 * Equipped creature has "{3}, {Q}: This creature gets +2/+2 until end of turn." ({Q} is the untap symbol.)
 * Equip {0}
 *
 * The granted ability lives on the host, so [Costs.Untap] untaps the equipped creature and
 * [EffectTarget.Self] is that creature.
 */
val UmbralMantle = card("Umbral Mantle") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature has \"{3}, {Q}: This creature gets +2/+2 until end of turn.\" " +
        "({Q} is the untap symbol.)\nEquip {0}"

    staticAbility {
        ability = GrantActivatedAbility(
            ability = grantedActivatedAbility {
                cost = Costs.Composite(Costs.Mana("{3}"), Costs.Untap)
                effect = Effects.ModifyStats(2, 2, EffectTarget.Self)
            }
        )
    }

    equipAbility("{0}")

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "267"
        artist = "Richard Sardinha"
        flavorText = "It harnesses the power of night in a land where daylight fears to show itself."
        imageUri = "https://cards.scryfall.io/normal/front/1/0/10e35711-aec9-4024-a2a6-9efff8c71df2.jpg"
    }
}
