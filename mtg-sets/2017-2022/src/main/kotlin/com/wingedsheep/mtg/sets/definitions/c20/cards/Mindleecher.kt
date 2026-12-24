package com.wingedsheep.mtg.sets.definitions.c20.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.FaceDownMode
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry
import com.wingedsheep.sdk.scripting.references.Player

val Mindleecher = card("Mindleecher") {
    manaCost = "{4}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Nightmare"
    power = 5
    toughness = 5
    oracleText = "Mutate {4}{B} (If you cast this spell for its mutate cost, put it over or under target non-Human " +
        "creature you own. They mutate into the creature on top plus all abilities from under it.)\n" +
        "Flying\n" +
        "Whenever this creature mutates, exile the top card of each opponent's library face down. You may " +
        "look at and play those cards for as long as they remain exiled."

    keywordAbility(KeywordAbility.mutate("{4}{B}"))

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.mutates()
        effect = Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(1, Player.EachOpponent))
            val exiled = moveTracked(
                top,
                CardDestination.ToZone(Zone.EXILE),
                faceDown = FaceDownMode.HIDDEN,
                lookableInExile = true,
            )
            run(Effects.GrantMayPlayFromExile(exiled, MayPlayExpiry.Permanent))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "44"
        artist = "Antonio José Manzanedo"
        imageUri = "https://cards.scryfall.io/normal/front/2/b/2bf6b21a-8e18-400c-a39c-d693e487e47b.jpg?1783931218"
        ruling("2020-04-17", "Mindleecher doesn’t change when you can cast the exiled cards. For example, if you exile a creature card without flash, you can cast it only during your main phase when the stack is empty.")
        ruling("2020-04-17", "In a multiplayer game, if a player leaves the game, all cards that player owns leave as well. If you leave the game, any spells or permanents you control from Mindleecher are exiled, and any cards remaining in exile remain face down indefinitely. No player may look at them.")
        ruling("2020-04-17", "You may look at and play those cards even if Mindleecher leaves the battlefield. If another player gains control of Mindleecher, that player can’t look at or play the cards, and you still can.")
        ruling("2020-04-17", "You pay the costs for the exiled cards if you cast them. You may pay alternative costs such as mutate rather than a card’s mana cost.")
        ruling("2020-04-17", "You can play lands this way only if you have remaining land plays available for the turn.")
        ruling("2020-04-17", "Casting the card causes it to leave exile. You can’t cast it multiple times.")
    }
}
