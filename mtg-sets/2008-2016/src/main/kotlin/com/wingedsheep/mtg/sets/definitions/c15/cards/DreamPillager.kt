package com.wingedsheep.mtg.sets.definitions.c15.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.events.Recipient

val DreamPillager = card("Dream Pillager") {
    manaCost = "{5}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Dragon"
    power = 4
    toughness = 4
    oracleText = "Flying\n" +
        "Whenever this creature deals combat damage to a player, exile that many cards from the top of " +
        "your library. Until end of turn, you may cast spells from among those exiled cards."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.Pipeline {
            val cards = gather(CardSource.TopOfLibrary(DynamicAmounts.triggerDamageAmount()))
            exile(cards)
            run(Effects.GrantMayPlayFromExile(cards, nonLandOnly = true))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "25"
        artist = "Min Yum"
        flavorText = "Its wings shimmer with dreams absorbed from its enemies."
        imageUri = "https://cards.scryfall.io/normal/front/8/a/8afc7b68-8b01-47f3-b941-7e362b45ea12.jpg?1783938111"
        ruling("2015-11-04", "Any cards you don't cast will remain exiled.")
        ruling("2015-11-04", "The cards are exiled face up.")
        ruling("2015-11-04", "If you cast an instant or sorcery card this way, it will go to your graveyard after it resolves, fails to resolve, or is countered. It won't return to exile.")
        ruling("2015-11-04", "Exiling all the cards from your library this way won't cause you to lose the game. You'll lose only if you attempt to draw a card from an empty library.")
        ruling("2015-11-04", "Casting a card this way follows the normal rules for casting the card. You must pay its costs, and you must follow all applicable timing rules. For example, if one of the cards is a creature card, you can cast that card only during your main phase while the stack is empty.")
    }
}
