package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BlackWidowDaringOperative = card("Black Widow, Daring Operative") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Human Spy Hero"
    power = 3
    toughness = 4
    oracleText = "Menace (This creature can't be blocked except by two or more creatures.)\n" +
        "When Black Widow enters, mill three cards. (Put the top three cards of your library into your " +
        "graveyard.)\n" +
        "Whenever Black Widow deals combat damage to a player, each opponent loses life equal to the " +
        "number of creature cards in your graveyard."

    keywords(Keyword.MENACE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Patterns.Library.mill(3)
    }

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.LoseLife(DynamicAmounts.creatureCardsInYourGraveyard(), EffectTarget.PlayerRef(Player.EachOpponent))
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "831"
        artist = "Julie Bell"
        imageUri = "https://cards.scryfall.io/normal/front/b/1/b1dc3b66-51a2-4ed5-ac79-5dcc39fd8ca4.jpg?1783902998"
    }
}
