package com.wingedsheep.mtg.sets.definitions.woc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.FaceDownMode
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry
import com.wingedsheep.sdk.scripting.references.Player

val BlightwingBandit = card("Blightwing Bandit") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Faerie Rogue"
    power = 2
    toughness = 2
    oracleText = "Flying, deathtouch\n" +
        "Whenever you cast your first spell during each opponent's turn, look at the top card of that " +
        "player's library, then exile it face down. You may play that card for as long as it remains " +
        "exiled, and mana of any type can be spent to cast it."

    keywords(Keyword.FLYING, Keyword.DEATHTOUCH)

    triggeredAbility {
        trigger = Triggers.you.castsNth(1)
        triggerRestriction = Conditions.IsOpponentsTurn
        effect = Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(DynamicAmounts.fixed(1), Player.ActivePlayer))
            exile(top, owner = Player.ActivePlayer, faceDown = FaceDownMode.HIDDEN)
            run(Effects.GrantMayPlayFromExile(top, MayPlayExpiry.Permanent, withAnyManaType = true))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "13"
        artist = "Marie Magny"
        imageUri = "https://cards.scryfall.io/normal/front/b/9/b91c8318-85a0-4c2e-9cef-cc00429218b1.jpg?1783914988"
        ruling("2023-09-01", "If you leave the game, the cards remain exiled face down indefinitely. No player may look at them.")
        ruling("2023-09-01", "Blightwing Bandit doesn't change when you can cast a spell. For example, if you exile a creature card without flash, you can cast it only during your main phase when the stack is empty.")
        ruling("2023-09-01", "Casting an exiled card causes it to leave exile. You can't cast it multiple times.")
        ruling("2023-09-01", "The six types of mana are white, blue, black, red, green, and colorless. Snow mana is not a type of mana. Blightwing Bandit won't let you pay a snow cost using mana produced by a nonsnow source.")
        ruling("2023-09-01", "You may look at and cast the exiled cards (and spend mana of any type to do so) even if Blightwing Bandit leaves the battlefield. If another player gains control of Blightwing Bandit, that player can't look at or cast the cards, and you still can.")
        ruling("2023-09-01", "You pay the costs for an exiled card if you cast it. You may pay any alternative costs the card has rather than the card's mana cost.")
    }
}
