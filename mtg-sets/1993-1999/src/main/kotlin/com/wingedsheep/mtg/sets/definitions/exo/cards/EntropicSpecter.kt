package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val EntropicSpecter = card("Entropic Specter") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Specter Spirit"
    oracleText = "Flying\n" +
        "As this creature enters, choose an opponent.\n" +
        "Entropic Specter's power and toughness are each equal to the number of cards in the chosen " +
        "player's hand.\n" +
        "Whenever this creature deals damage to a player, that player discards a card."

    keywords(Keyword.FLYING)

    replacementEffect(EntersWithChoice(ChoiceType.OPPONENT))

    dynamicStats(DynamicAmounts.count(Player.ChosenOpponent, Zone.HAND))

    triggeredAbility {
        trigger = Triggers.self.dealsDamage(Recipient.AnyPlayer)
        effect = Patterns.Hand.discardCards(1, EffectTarget.PlayerRef(Player.TriggeringPlayer))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "61"
        artist = "Ron Spencer"
        imageUri = "https://cards.scryfall.io/normal/front/b/d/bdb04d81-b0ab-4bc7-935d-c31005887240.jpg?1783946517"
        ruling("2004-10-04", "The opponent does not discard a card if all the damage is prevented.")
        ruling("2004-10-04", "You choose one opposing player during resolution and it only affects that one player. This choice is not changed even if this card changes controllers. It becomes 0/0 if the chosen player leaves the game.")
    }
}
