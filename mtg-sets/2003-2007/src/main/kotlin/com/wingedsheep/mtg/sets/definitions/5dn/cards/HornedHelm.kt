package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val HornedHelm = card("Horned Helm") {
    manaCost = "{2}"
    colorIdentity = "G"
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature gets +1/+1 and has trample.\n" +
        "{G}{G}: Attach this Equipment to target creature you control.\n" +
        "Equip {1} ({1}: Attach to target creature you control. Equip only as a sorcery.)"

    staticAbility {
        ability = ModifyStats(1, 1, GroupFilter.attachedCreature())
    }

    staticAbility {
        ability = GrantKeyword(Keyword.TRAMPLE, GroupFilter.attachedCreature())
    }

    activatedAbility {
        cost = Costs.Mana("{G}{G}")
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.AttachEquipment(t)
    }

    equipAbility("{1}")

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "132"
        artist = "Martina Pilcerova"
        imageUri = "https://cards.scryfall.io/normal/front/7/4/749c408a-0a19-44a3-a436-295380573f91.jpg?1783944379"
    }
}
