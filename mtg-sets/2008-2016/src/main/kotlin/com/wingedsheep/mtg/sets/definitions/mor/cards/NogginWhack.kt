package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser

/**
 * Noggin Whack
 * {2}{B}{B}
 * Kindred Sorcery — Rogue
 * Prowl {1}{B} (You may cast this for its prowl cost if you dealt combat damage to a player this turn with a Rogue.)
 * Target player reveals three cards from their hand. You choose two of them. That player discards those cards.
 *
 * The targeted player picks which three cards to reveal; the caster then picks two of those. With fewer
 * than three cards in hand the player reveals all of them, and with two or fewer every revealed card is
 * discarded (ruling) — `chooseExactly` takes the whole collection when it holds no more than the count.
 */
val NogginWhack = card("Noggin Whack") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Kindred Sorcery — Rogue"
    oracleText = "Prowl {1}{B} (You may cast this for its prowl cost if you dealt combat damage to a player this turn with a Rogue.)\n" +
        "Target player reveals three cards from their hand. You choose two of them. That player discards those cards."

    keywordAbility(KeywordAbility.prowl("{1}{B}"))

    spell {
        val player = target(Targets.Player)
        effect = Effects.Pipeline {
            val hand = gather(CardSource.FromZone(Zone.HAND, player.asPlayer))
            val revealed = chooseExactly(
                3,
                from = hand,
                chooser = Chooser.TargetPlayer,
                prompt = "Choose three cards from your hand to reveal",
                selectedLabel = "Reveal"
            )
            reveal(revealed, fromZone = Zone.HAND)
            val toDiscard = chooseExactly(
                2,
                from = revealed,
                chooser = Chooser.Controller,
                prompt = "Choose two of the revealed cards for that player to discard",
                selectedLabel = "Discard"
            )
            discard(toDiscard, player.asPlayer)
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "70"
        artist = "Alan Pollack"
        imageUri = "https://cards.scryfall.io/normal/front/9/3/932649ab-ed5e-405f-986f-855d8a7c8eb2.jpg?1783942791"
        ruling("2008-04-01", "If the player has fewer than three cards in their hand, the player reveals all of them, you choose all of them, and they're all discarded.")
        ruling("2024-06-07", "This cards was originally printed with the \"tribal\" card type. That card type has been replaced with \"kindred\". This change does not affect the gameplay function of this card.")
    }
}
