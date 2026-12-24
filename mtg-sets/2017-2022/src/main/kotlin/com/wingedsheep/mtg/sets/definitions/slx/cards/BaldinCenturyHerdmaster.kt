package com.wingedsheep.mtg.sets.definitions.slx.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BaldinCenturyHerdmaster = card("Baldin, Century Herdmaster") {
    manaCost = "{4}{W}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Warrior"
    power = 0
    toughness = 7
    oracleText = "During your turn, each creature assigns combat damage equal to its toughness rather than its power.\n" +
        "Whenever Baldin attacks, up to one hundred target creatures each get +0/+X until end of turn, " +
        "where X is the number of cards in your hand."

    staticAbility {
        ability = GrantKeyword(AbilityFlag.ASSIGNS_COMBAT_DAMAGE_AS_TOUGHNESS.name, GroupFilter.AllCreatures)
        condition = Conditions.IsYourTurn
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        targets(TargetFilter.Creature, count = 100, optional = true)
        effect = Effects.ForEachTarget(
            Effects.ModifyStats(DynamicAmounts.fixed(0), DynamicAmounts.cardsInYourHand(), EffectTarget.ContextTarget(0))
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "10"
        artist = "Zoltan Boros"
        imageUri = "https://cards.scryfall.io/normal/front/e/f/ef84fedd-43a9-4c42-9f8a-e8147cc5eea2.jpg?1783917775"
        ruling("2024-11-08", "For the purposes of deck construction, format legality, and all rules, abilities, and effects that refer to a card’s name, this card’s name is the same as that of E. Honda, Sumo Champion.")
    }
}
