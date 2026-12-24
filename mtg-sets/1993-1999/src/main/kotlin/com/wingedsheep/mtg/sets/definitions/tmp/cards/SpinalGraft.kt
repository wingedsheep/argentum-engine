package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val SpinalGraft = card("Spinal Graft") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature gets +3/+3.\n" +
        "When enchanted creature becomes the target of a spell or ability, destroy that creature. It can't " +
        "be regenerated."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = ModifyStats(3, 3, GroupFilter.attachedCreature())
    }

    triggeredAbility {
        trigger = Triggers.attached.becomesTarget()
        effect = Effects.Destroy(EffectTarget.TriggeringEntity, noRegenerate = true)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "159"
        artist = "Ron Spencer"
        flavorText = "\"This one has not screamed enough to show effective implantation. Kill it.\"\n—Volrath"
        imageUri = "https://cards.scryfall.io/normal/front/3/a/3a073b0c-2309-4070-a18e-0937ec8d4d1c.jpg?1783946634"
    }
}
