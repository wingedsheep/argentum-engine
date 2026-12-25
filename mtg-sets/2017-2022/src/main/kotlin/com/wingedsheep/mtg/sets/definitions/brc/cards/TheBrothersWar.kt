package com.wingedsheep.mtg.sets.definitions.brc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.AnyTarget
import com.wingedsheep.sdk.scripting.targets.TargetPlayer

val TheBrothersWar = card("The Brothers' War") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment — Saga"
    oracleText = "(As this Saga enters and after your draw step, add a lore counter. Sacrifice after III.)\n" +
        "I — Create two tapped Powerstone tokens.\n" +
        "II — Choose two target players. Until your next turn, each creature they control attacks the " +
        "other chosen player each combat if able.\n" +
        "III — This Saga deals X damage to any target and X damage to any other target, where X is the " +
        "number of artifacts you control."

    sagaChapter(1) {
        effect = Effects.CreatePowerstone(2, tapped = true)
    }

    sagaChapter(2) {
        val (first, second) = targets(TargetPlayer(count = 2))
        effect = Effects.MustAttackGroup(
            GroupFilter(GameObjectFilter.Creature.targetPlayerControls(first)), second, Duration.UntilYourNextTurn
        ) then Effects.MustAttackGroup(
            GroupFilter(GameObjectFilter.Creature.targetPlayerControls(second)), first, Duration.UntilYourNextTurn
        )
    }

    sagaChapter(3) {
        val (first, second) = targets(AnyTarget(count = 2))
        val amount = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Artifact).count()
        effect = Effects.DealDamage(amount, first) then Effects.DealDamage(amount, second)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "22"
        artist = "Mark Poole"
        imageUri = "https://cards.scryfall.io/normal/front/5/6/5615a50b-3b8b-4d31-b351-1725b730ef0b.jpg?1783919715"
        ruling("2022-10-14", "Powerstone tokens are a kind of predefined token. Each one has the artifact subtype \"Powerstone\" and the ability \"{T}: Add {C}. This mana can't be spent to cast a nonartifact spell.\"")
        ruling("2022-10-14", "Although all the cards in The Brothers' War that create Powerstone tokens create a tapped Powerstone token, entering the battlefield tapped isn't part of the token's definition. Notably, if you create a token that is a copy of a Powerstone token, the token copy won't enter the battlefield tapped.")
        ruling("2022-10-14", "You can use the {C} added by a Powerstone token on anything that isn't a nonartifact spell. This includes paying costs to activate abilities of both artifact and nonartifact permanents, paying ward costs, and so on.")
    }
}
