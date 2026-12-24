package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.teamwork
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.LoseAllAbilities
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val QuantumReduction = card("Quantum Reduction") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Teamwork 2 (As an additional cost to cast this spell, you may tap any number of creatures you " +
        "control with total power 2 or more.)\n" +
        "You may cast this spell as though it had flash if it's cast using teamwork.\n" +
        "Enchant creature\n" +
        "Enchanted creature gets -5/-0 and loses all abilities."

    teamwork(2, grantsFlashTiming = true)

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = ModifyStats(-5, 0, GroupFilter.attachedCreature())
    }

    staticAbility {
        ability = LoseAllAbilities(filter = GroupFilter.attachedCreature())
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "635"
        artist = "Justine Cruz"
        imageUri = "https://cards.scryfall.io/normal/front/e/b/ebeca5ab-ab9b-4f63-8313-5e2322617693.jpg?1783903070"
    }
}
