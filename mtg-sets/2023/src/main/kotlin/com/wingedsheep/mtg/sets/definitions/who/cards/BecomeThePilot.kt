package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlocked
import com.wingedsheep.sdk.scripting.ControlEnchantedPermanent
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val BecomeThePilot = card("Become the Pilot") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant noncommander creature\n" +
        "You control enchanted creature.\n" +
        "Enchanted creature gets +2/+2 and can't be blocked unless it's attacking its owner or a permanent " +
        "its owner controls."

    auraTarget = TargetObject(filter = TargetFilter(GameObjectFilter.Creature.withStatePredicate(StatePredicate.Not(StatePredicate.IsCommander))))

    staticAbility {
        ability = ControlEnchantedPermanent
    }

    staticAbility {
        ability = ModifyStats(2, 2, GroupFilter.attachedCreature())
    }

    staticAbility {
        ability = CantBeBlocked(GroupFilter.attachedCreature())
        condition = Conditions.Not(
            Conditions.EntityMatches(
                EffectTarget.EnchantedCreature,
                GameObjectFilter.Creature.attackingPlayer(EffectTarget.PlayerRef(Player.OwnerOf("enchanted creature", EffectTarget.EnchantedCreature)), orTheirPermanents = true)
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "37"
        artist = "Irina Nordsol"
        imageUri = "https://cards.scryfall.io/normal/front/1/5/15927163-f203-4d45-b78f-70eafb941bfd.jpg?1783914672"
        ruling("2023-10-13", "Only planeswalker and battle permanents can be attacked. Other permanents, such as creatures, can't be attacked.")
    }
}
