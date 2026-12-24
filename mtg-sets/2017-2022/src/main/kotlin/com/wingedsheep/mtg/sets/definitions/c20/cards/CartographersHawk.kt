package com.wingedsheep.mtg.sets.definitions.c20.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CartographersHawk = card("Cartographer's Hawk") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Bird"
    power = 2
    toughness = 1
    oracleText = "Flying\n" +
        "When this creature deals combat damage to a player who controls more lands than you, return it to " +
        "its owner's hand. If you do, you may search your library for a Plains card, put it onto the " +
        "battlefield tapped, then shuffle."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        triggerRestriction = Conditions.CompareAmounts(
            DynamicAmounts.battlefield(Player.TriggeringPlayer, GameObjectFilter.Land).count(),
            ComparisonOperator.GT,
            DynamicAmounts.landsYouControl(),
        )
        effect = Effects.IfYouDo(
            action = Effects.ReturnToHand(EffectTarget.Self),
            then = Effects.May(
                Patterns.Library.searchLibrary(
                    filter = GameObjectFilter.Any.withSubtype("Plains"),
                    destination = SearchDestination.BATTLEFIELD,
                    entersTapped = true,
                )
            ),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "24"
        artist = "Donato Giancola"
        imageUri = "https://cards.scryfall.io/normal/front/1/b/1b1d26c3-ce06-4d46-87fc-7623edae85b2.jpg?1783931225"
        ruling("2020-04-17", "If Cartographer’s Hawk leaves the battlefield before its triggered ability resolves, you can’t return it to its owner’s hand from its new zone.")
    }
}
