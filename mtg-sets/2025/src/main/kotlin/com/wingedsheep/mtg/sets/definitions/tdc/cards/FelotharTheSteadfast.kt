package com.wingedsheep.mtg.sets.definitions.tdc.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CanAttackDespiteDefender
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val FelotharTheSteadfast = card("Felothar the Steadfast") {
    manaCost = "{1}{W}{B}{G}"
    colorIdentity = "WBG"
    typeLine = "Legendary Creature — Human Warrior"
    power = 0
    toughness = 5
    oracleText = "Each creature you control assigns combat damage equal to its toughness rather than its power.\n" +
        "Creatures you control can attack as though they didn't have defender.\n" +
        "{3}, {T}, Sacrifice another creature: Draw cards equal to the sacrificed creature's toughness, " +
        "then discard cards equal to its power."

    staticAbility {
        ability = GrantKeyword(AbilityFlag.ASSIGNS_COMBAT_DAMAGE_AS_TOUGHNESS.name, GroupFilter.AllCreaturesYouControl)
    }

    staticAbility {
        ability = CanAttackDespiteDefender(filter = GroupFilter.AllCreaturesYouControl)
    }

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{3}"), Costs.Tap, Costs.SacrificeAnother(GameObjectFilter.Creature)
        )
        effect = Effects.DrawCards(DynamicAmounts.sacrificedToughness()) then
            Effects.Discard(DynamicAmounts.sacrificedPower())
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "4"
        artist = "Zoltan Boros"
        imageUri = "https://cards.scryfall.io/normal/front/2/c/2c3549f6-25df-4ea7-84ad-922ccd4af6b2.jpg?1783907190"
        ruling("2025-04-04", "Felothar’s first ability doesn’t actually change any creature’s power. It changes only the amount of combat damage those creatures assign. All other rules and effects that check power or toughness use the real values.")
    }
}
