package com.wingedsheep.mtg.sets.definitions.dom.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ChandraBoldPyromancer = card("Chandra, Bold Pyromancer") {
    manaCost = "{4}{R}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Planeswalker — Chandra"
    startingLoyalty = 5
    oracleText = "+1: Add {R}{R}. Chandra deals 2 damage to target player.\n" +
        "−3: Chandra deals 3 damage to target creature or planeswalker.\n" +
        "−7: Chandra deals 10 damage to target player and each creature and planeswalker they control."

    loyaltyAbility(+1) {
        val t = target(Targets.Player)
        effect = Effects.AddMana(Color.RED, 2) then Effects.DealDamage(2, t)
    }

    loyaltyAbility(-3) {
        val t = target(Targets.CreatureOrPlaneswalker)
        effect = Effects.DealDamage(3, t)
    }

    loyaltyAbility(-7) {
        val t = target(Targets.Player)
        effect = Effects.DealDamage(10, t) then Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.CreatureOrPlaneswalker.targetPlayerControls(t)),
            Effects.DealDamage(10, EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "275"
        artist = "Zack Stella"
        imageUri = "https://cards.scryfall.io/normal/front/b/a/ba9d2384-5c3f-4eb1-86b4-26ee13f1c767.jpg?1783934935"
        ruling("2018-04-27", "Chandra's last ability targets only the player. Creatures and planeswalkers that player controls with hexproof will be dealt damage.")
        ruling("2018-04-27", "Chandra's first ability can't target a planeswalker.")
    }
}
