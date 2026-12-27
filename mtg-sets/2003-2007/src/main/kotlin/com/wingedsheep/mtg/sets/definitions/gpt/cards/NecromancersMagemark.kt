package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.RedirectZoneChange
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val NecromancersMagemark = card("Necromancer's Magemark") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Creatures you control that are enchanted get +1/+1.\n" +
        "If a creature you control that's enchanted would die, return it to its owner's hand instead."

    auraTarget = TargetObject(filter = TargetFilter.Creature)
    val enchanted = GameObjectFilter.Creature.youControl().enchanted()

    staticAbility {
        ability = ModifyStats(1, 1, GroupFilter(enchanted))
    }

    replacementEffect(
        RedirectZoneChange(
            newDestination = Zone.HAND,
            appliesTo = EventPattern.ZoneChangeEvent(
                filter = enchanted, from = Zone.BATTLEFIELD, to = Zone.GRAVEYARD
            ),
        )
    )

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "53"
        artist = "Brandon Kitkouski"
        imageUri = "https://cards.scryfall.io/normal/front/3/b/3b045121-7742-41ee-be27-591692f42331.jpg"
        ruling("2006-02-01", "Necromancer's Magemark's effect prevents the creature from ever reaching a graveyard, so abilities such as Haunt never trigger.")
        ruling("2006-02-01", "Necromancer's Magemark returns only the creatures. The Auras attached to those creatures fall off and are put in their owner's graveyard.")
    }
}
