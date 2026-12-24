package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val CranialPlating = card("Cranial Plating") {
    manaCost = "{2}"
    colorIdentity = "B"
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature gets +1/+0 for each artifact you control.\n" +
        "{B}{B}: Attach this Equipment to target creature you control.\n" +
        "Equip {1}"

    staticAbility {
        ability = GrantDynamicStats(
            filter = GroupFilter.attachedCreature(),
            powerBonus = DynamicAmounts.count(Player.You, Zone.BATTLEFIELD, GameObjectFilter.Artifact),
            toughnessBonus = DynamicAmounts.fixed(0)
        )
    }

    activatedAbility {
        cost = Costs.Mana("{B}{B}")
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.AttachEquipment(t)
    }

    equipAbility("{1}")

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "113"
        artist = "Adam Rex"
        imageUri = "https://cards.scryfall.io/normal/front/9/0/90ea95d0-9f95-462b-a080-22a5da7b2e97.jpg?1783944384"
        ruling("2021-03-19", "Cranial Plating is counted by its own ability, so it gives at least +1/+0.")
        ruling("2021-03-19", "Cranial Plating's first activated ability is similar to an equip ability, but it's not an equip ability. Most importantly, it can be activated any time you could cast an instant, even during another player's turn.")
    }
}
