package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val HealersHeaddress = card("Healer's Headdress") {
    manaCost = "{2}"
    colorIdentity = "W"
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature gets +0/+2 and has \"{T}: Prevent the next 1 damage that would be dealt to any " +
        "target this turn.\"\n" +
        "{W}{W}: Attach this Equipment to target creature you control.\n" +
        "Equip {1} ({1}: Attach to target creature you control. Equip only as a sorcery.)"

    staticAbility {
        ability = ModifyStats(0, 2, GroupFilter.attachedCreature())
    }

    staticAbility {
        ability = GrantActivatedAbility(grantedActivatedAbility {
            cost = Costs.Tap
            val t = target(Targets.Any)
            effect = Effects.PreventDamage(target = t, amount = DynamicAmounts.fixed(1))
        })
    }

    activatedAbility {
        cost = Costs.Mana("{W}{W}")
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.AttachEquipment(t)
    }

    equipAbility("{1}")

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "129"
        artist = "Carl Critchlow"
        imageUri = "https://cards.scryfall.io/normal/front/9/5/9565f076-54a6-43d6-bcf0-dcb932f6c116.jpg?1783944380"
    }
}
