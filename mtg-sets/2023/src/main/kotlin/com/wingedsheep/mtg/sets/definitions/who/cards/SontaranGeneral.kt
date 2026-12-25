package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.AttackPredicate
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.OwnerDistribution

val SontaranGeneral = card("Sontaran General") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Alien Soldier"
    power = 5
    toughness = 5
    oracleText = "Trample, haste\n" +
        "Battalion — Whenever this creature and at least two other creatures attack, for each opponent, " +
        "goad up to one target creature that player controls. Those creatures can't block this turn. " +
        "(Until your next turn, they attack each combat if able and attack a player other than you if able.)"

    keywords(Keyword.TRAMPLE, Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.self.attacks(setOf(AttackPredicate.AttackerCountAtLeast(3)))
        targets(TargetFilter.CreatureOpponentControls, ownerDistribution = OwnerDistribution.UP_TO_ONE, distributeByController = true)
        effect = Effects.ForEachTarget(Effects.Goad(EffectTarget.ContextTarget(0)), Effects.CantBlock(EffectTarget.ContextTarget(0)))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "96"
        artist = "Anton Solovianchyk"
        imageUri = "https://cards.scryfall.io/normal/front/c/b/cb70fa62-fea1-4e91-a8a1-64b43b777091.jpg?1783914648"
    }
}
