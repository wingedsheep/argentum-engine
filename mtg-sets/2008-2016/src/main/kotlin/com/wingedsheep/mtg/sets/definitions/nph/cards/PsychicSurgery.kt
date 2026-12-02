package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Psychic Surgery — New Phyrexia #44
 * {1}{U} · Enchantment · Rare
 *
 * Whenever an opponent shuffles their library, you may look at the top two cards of that library.
 * You may exile one of those cards. Then put the rest on top of that library in any order.
 */
val PsychicSurgery = card("Psychic Surgery") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "Whenever an opponent shuffles their library, you may look at the top two cards of that " +
        "library. You may exile one of those cards. Then put the rest on top of that library in any order."

    triggeredAbility {
        trigger = Triggers.anOpponent.shufflesLibrary()
        effect = Effects.May(
            Effects.Pipeline {
                val looked = gather(CardSource.TopOfLibrary(2, Player.TriggeringPlayer))
                val (exiled, rest) = chooseUpToSplit(
                    1,
                    from = looked,
                    prompt = "You may exile one of those cards",
                    selectedLabel = "Exile",
                    remainderLabel = "Put on top"
                )
                exile(exiled, Player.TriggeringPlayer)
                toLibraryTop(rest, Player.TriggeringPlayer)
            },
            prompt = "Look at the top two cards of that library?"
        )
        description = "Whenever an opponent shuffles their library, you may look at the top two cards of that " +
            "library. You may exile one of those cards. Then put the rest on top of that library in any order."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "44"
        artist = "Anthony Francisco"
        imageUri = "https://cards.scryfall.io/normal/front/5/1/51ea9a6d-d6ca-48cb-adac-958ad0e7440c.jpg?1783941319"
        ruling(
            "2011-06-01",
            "You look at the top two cards of that library as the triggered ability resolves. That happens " +
                "after your opponent is done shuffling."
        )
        ruling(
            "2011-06-01",
            "If your opponent's library has one card in it and they are instructed to shuffle that library, " +
                "Psychic Surgery will trigger. You may exile the one card in that library."
        )
        ruling(
            "2011-06-01",
            "In most cases, Green Sun's Zenith instructs you to shuffle your library twice. Although " +
                "shuffling that library only once is an acceptable shortcut, Psychic Surgery's ability " +
                "will still trigger twice."
        )
    }
}
