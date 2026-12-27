package com.wingedsheep.mtg.sets.definitions.clu.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.OwnerDistribution

val FrenziedGorespawn = card("Frenzied Gorespawn") {
    manaCost = "{3}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Creature — Horror"
    power = 4
    toughness = 4
    oracleText = "When this creature enters, for each opponent, goad target creature that player controls. (Until your next turn, those creatures attack each combat if able and attack a player other than you if able.)\n" +
        "Whenever one or more creatures attack one of your opponents, those creatures gain menace until end of turn."

    triggeredAbility {
        trigger = Triggers.self.enters()
        targets(
            TargetFilter.CreatureOpponentControls,
            ownerDistribution = OwnerDistribution.EXACTLY_ONE,
            distributeByController = true
        )
        effect = Effects.ForEachTarget(Effects.Goad(EffectTarget.ContextTarget(0)))
    }

    triggeredAbility {
        trigger = Triggers.anyPlayer.attacksAPlayer(attacked = Player.EachOpponent)
        effect = Effects.ForEachInCollection(
            CollectionSlot.TriggerCaptured,
            Effects.GrantKeyword(Keyword.MENACE, EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "32"
        artist = "Kekai Kotaki"
        imageUri = "https://cards.scryfall.io/normal/front/f/b/fb8719b0-69d7-4d43-8d9b-fa268358a9b8.jpg?1783912575"
        ruling("2024-02-02", "Creatures your opponents control attacking one of your opponents will cause Frenzied Gorespawn's ability to trigger.")
        ruling("2024-02-02", "Only creatures attacking your opponents will gain menace until end of turn. Creatures attacking planeswalkers or battles won't gain menace, no matter who controls or protects those permanents.")
    }
}
