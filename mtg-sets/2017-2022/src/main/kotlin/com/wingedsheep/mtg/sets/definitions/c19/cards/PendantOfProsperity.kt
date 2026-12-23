package com.wingedsheep.mtg.sets.definitions.c19.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val PendantOfProsperity = card("Pendant of Prosperity") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "This artifact enters under the control of an opponent of your choice.\n" +
        "{2}, {T}: Draw a card, then you may put a land card from your hand onto the battlefield. This " +
        "artifact's owner draws a card, then that player may put a land card from their hand onto the " +
        "battlefield."

    replacementEffect(EntersWithChoice(ChoiceType.OPPONENT, chosenOpponentControls = true))

    val benefit = Effects.DrawCards(1) then Patterns.Hand.putFromHand(GameObjectFilter.Land)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap)
        effect = benefit then Effects.ForEachPlayer(Player.OwnerOfSource, benefit)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "56"
        artist = "Raoul Vitale"
        imageUri = "https://cards.scryfall.io/normal/front/5/3/531f70f5-b667-436f-9a45-41dd08439191.jpg?1783932792"
        ruling("2019-08-23", "In a multiplayer game, if Pendant of Prosperity's owner leaves the game, Pendant of Prosperity leaves the game with them. If Pendant of Prosperity's controller leaves the game, Pendant of Prosperity is exiled (assuming that player wasn't also Pendant of Prosperity's owner).")
        ruling("2019-08-23", "If you control your own Pendant of Prosperity and activate its last ability, you'll draw a card, then you may put a land card onto the battlefield, then you'll draw a second card, then you may once again put a land card onto the battlefield.")
        ruling("2019-08-23", "Pendant of Prosperity's effect doesn't count as playing a land. It can put a land card onto the battlefield even if you've already played your land for the turn, and even if it's not your turn.")
    }
}
