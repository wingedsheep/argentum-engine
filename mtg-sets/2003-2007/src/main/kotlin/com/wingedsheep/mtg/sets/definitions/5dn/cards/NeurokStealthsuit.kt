package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val NeurokStealthsuit = card("Neurok Stealthsuit") {
    manaCost = "{2}"
    colorIdentity = "U"
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature has shroud. (It can't be the target of spells or abilities.)\n" +
        "{U}{U}: Attach this Equipment to target creature you control.\n" +
        "Equip {1} ({1}: Attach to target creature you control. Equip only as a sorcery.)"

    staticAbility {
        ability = GrantKeyword(Keyword.SHROUD, GroupFilter.attachedCreature())
    }

    activatedAbility {
        cost = Costs.Mana("{U}{U}")
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.AttachEquipment(t)
    }

    equipAbility("{1}")

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "140"
        artist = "Francis Tsai"
        imageUri = "https://cards.scryfall.io/normal/front/a/6/a65ad83a-7374-435d-a5bd-2dd455fa6420.jpg?1783944377"
    }
}
