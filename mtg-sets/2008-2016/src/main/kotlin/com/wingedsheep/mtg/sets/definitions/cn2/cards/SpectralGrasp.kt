package com.wingedsheep.mtg.sets.definitions.cn2.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttackYou
import com.wingedsheep.sdk.scripting.CantBeBlockedBy
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val SpectralGrasp = card("Spectral Grasp") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature can't attack you or planeswalkers you control.\n" +
        "Enchanted creature can't block creatures you control."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = CantAttackYou(GroupFilter.attachedCreature(), coversPlaneswalkers = true)
    }

    staticAbility {
        ability = CantBeBlockedBy(GameObjectFilter.Creature.attachedToBySource(), GroupFilter.AllCreaturesYouControl)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "24"
        artist = "Tyler Jacobson"
        imageUri = "https://cards.scryfall.io/normal/front/1/6/16aebed7-3dd8-4f76-94fc-da3c0e5251ba.jpg?1783937362"
    }
}
