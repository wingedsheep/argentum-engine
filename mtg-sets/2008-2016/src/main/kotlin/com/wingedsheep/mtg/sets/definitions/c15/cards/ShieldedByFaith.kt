package com.wingedsheep.mtg.sets.definitions.c15.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val ShieldedByFaith = card("Shielded by Faith") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature has indestructible.\n" +
        "Whenever a creature enters, you may attach this Aura to that creature."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = GrantKeyword(Keyword.INDESTRUCTIBLE, Filters.EnchantedCreature)
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature).enters()
        effect = Effects.May(
            Effects.AttachEquipment(EffectTarget.TriggeringEntity),
            descriptionOverride = "Attach this Aura to that creature",
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "8"
        artist = "David Palumbo"
        imageUri = "https://cards.scryfall.io/normal/front/4/e/4ecbb947-2085-40ca-82a0-c2e1cbc94221.jpg?1783938116"
    }
}
