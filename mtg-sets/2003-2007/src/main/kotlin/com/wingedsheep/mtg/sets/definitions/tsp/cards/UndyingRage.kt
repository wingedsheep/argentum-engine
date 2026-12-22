package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Undying Rage — Time Spiral #184
 * {2}{R}
 * Enchantment — Aura
 * Enchant creature
 * Enchanted creature gets +2/+2 and can't block.
 * When this Aura is put into a graveyard from the battlefield, return it to its owner's hand.
 *
 * Maniacal Rage's statics plus Rancor's return trigger: "put into a graveyard from the
 * battlefield" is `Triggers.self.dies()` (the same zone change for a noncreature permanent),
 * which also catches the state-based Aura cleanup when the enchanted creature leaves. A spell
 * that fizzles goes to the graveyard from the stack, so it doesn't trigger (2022-12-08 ruling).
 */
val UndyingRage = card("Undying Rage") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature gets +2/+2 and can't block.\n" +
        "When this Aura is put into a graveyard from the battlefield, return it to its owner's hand."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = ModifyStats(2, 2)
    }

    staticAbility {
        ability = CantBlock(filter = GroupFilter.attachedCreature())
    }

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.ReturnToHand(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "184"
        artist = "Scott M. Fischer"
        flavorText = "Radha was born in Skyshroud, but her temper is undeniably Keldon."
        imageUri = "https://cards.scryfall.io/normal/front/4/f/4f7ff7d2-a8f1-4ce4-acad-828ef36afe07.jpg?1783943216"
        ruling(
            "2022-12-08",
            "If the target creature is an illegal target by the time Undying Rage tries to resolve, it doesn't resolve. It's put into its owner's graveyard from the stack rather than from the battlefield, so its last ability won't trigger."
        )
    }
}
