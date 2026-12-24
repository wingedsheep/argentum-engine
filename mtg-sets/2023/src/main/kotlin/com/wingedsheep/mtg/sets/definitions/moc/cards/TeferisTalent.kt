package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedLoyaltyAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.LoyaltyActivationPermission
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val TeferisTalent = card("Teferi's Talent") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant planeswalker\n" +
        "Enchanted planeswalker has \"[−12]: You get an emblem with 'You may activate loyalty abilities of " +
        "planeswalkers you control on any player's turn any time you could cast an instant.'\"\n" +
        "Whenever you draw a card, put a loyalty counter on enchanted planeswalker."

    auraTarget = TargetObject(filter = TargetFilter.Planeswalker)

    staticAbility {
        ability = GrantActivatedAbility(
            ability = grantedLoyaltyAbility(-12) {
                effect = Effects.CreatePermanentEmblem(
                    ownedStaticAbilities = listOf(LoyaltyActivationPermission(instantSpeed = true)),
                    emblemDescription = "You may activate loyalty abilities of planeswalkers you control any time you could cast an instant."
                )
            },
            filter = GroupFilter.attachedCreature()
        )
    }

    triggeredAbility {
        trigger = Triggers.you.draws()
        effect = Effects.AddCounters(CounterType.LOYALTY, 1, EffectTarget.EnchantedPermanent)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "74"
        artist = "Dominik Mayer"
        imageUri = "https://cards.scryfall.io/normal/front/5/6/56f642ae-68f3-4eeb-8b3f-a9fe1596231d.jpg?1783917250"
        ruling("2023-04-14", "You can activate one loyalty ability of each planeswalker you control during each of your turns, whether that ability is one it always has or the one it gains because of Teferi's Talent.")
    }
}
