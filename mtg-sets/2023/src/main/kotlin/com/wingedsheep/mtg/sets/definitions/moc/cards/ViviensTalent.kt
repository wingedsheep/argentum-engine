package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedLoyaltyAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val ViviensTalent = card("Vivien's Talent") {
    manaCost = "{1}{G}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant planeswalker\n" +
        "Enchanted planeswalker has \"[+1]: Look at the top four cards of your library. You may reveal a " +
        "creature or land card from among them and put it into your hand. Put the rest on the bottom of " +
        "your library in a random order.\"\n" +
        "Whenever a nontoken creature you control enters, put a loyalty counter on enchanted planeswalker."

    auraTarget = TargetObject(filter = TargetFilter.Planeswalker)

    staticAbility {
        ability = GrantActivatedAbility(
            ability = grantedLoyaltyAbility(1) {
                effect = Patterns.Library.lookAtTopRevealMatchingToHand(
                    4, GameObjectFilter.Creature or GameObjectFilter.Land,
                    "Reveal a creature or land card"
                )
            },
            filter = GroupFilter.attachedCreature()
        )
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl().nontoken()).enters()
        effect = Effects.AddCounters(CounterType.LOYALTY, 1, EffectTarget.EnchantedPermanent)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "78"
        artist = "Eli Minaya"
        imageUri = "https://cards.scryfall.io/normal/front/3/6/36dc7851-795b-4d59-bcd9-16d2c87d3e19.jpg?1783917245"
        ruling("2023-04-14", "You can activate one loyalty ability of each planeswalker you control during each of your turns, whether that ability is one it always has or the one it gains because of Vivien's Talent.")
    }
}
