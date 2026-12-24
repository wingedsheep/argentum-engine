package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.WardCost
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MightyServantOfLeukO = card("Mighty Servant of Leuk-o") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact — Vehicle"
    power = 6
    toughness = 6
    oracleText = "Trample\n" +
        "Ward—Discard a card.\n" +
        "Whenever this Vehicle becomes crewed for the first time each turn, if it was crewed by exactly " +
        "two creatures, it gains \"Whenever this creature deals combat damage to a player, draw two cards\" " +
        "until end of turn.\n" +
        "Crew 4"

    keywords(Keyword.TRAMPLE)

    keywordAbility(KeywordAbility.Ward(WardCost.Discard()))

    triggeredAbility {
        trigger = Triggers.self.becomesCrewed(firstTimeEachTurn = true)
        interveningIf = Conditions.CompareAmounts(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature.crewedOrSaddledSourceThisTurn()).count(), ComparisonOperator.EQ, DynamicAmounts.fixed(2))
        effect = Effects.GrantTriggeredAbility(
            TriggeredAbility.create(trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer), effect = Effects.DrawCards(2)),
            EffectTarget.Self
        )
    }

    keywordAbility(KeywordAbility.crew(4))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "324"
        artist = "Donato Giancola"
        imageUri = "https://cards.scryfall.io/normal/front/2/5/257f12c2-db58-413f-9896-6e556bd9c0d9.jpg?1783922671"
        ruling("2022-06-10", "An ability that triggers whenever a Vehicle \"becomes crewed\" triggers when its crew ability resolves. In this case, it will trigger only if exactly two creatures were tapped to pay the crew cost of the ability that caused it to become crewed for the first time that turn.")
    }
}
