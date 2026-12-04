package com.wingedsheep.mtg.sets.definitions.m11.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.namedFromVariable
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.LookAudience
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Conundrum Sphinx
 * {2}{U}{U}
 * Creature — Sphinx
 * 4/4
 *
 * Flying
 * Whenever this creature attacks, each player chooses a card name. Then each player reveals the
 * top card of their library. If the card a player revealed has the name they chose, that player
 * puts it into their hand. If it doesn't, that player puts it on the bottom of their library.
 *
 * Every name is chosen before anything is revealed: a [forEachPlayerCollecting] pass in APNAP
 * order (the active player names first, then each other player in turn order) has each player
 * name a card and sorts their own unseen top card ([LookAudience.None]) into a match or a miss by
 * *their own* name. Only then are all the top cards revealed at once and moved: each match into
 * its owner's hand (a per-card owner-routed return, since a library card bound for a hand would
 * otherwise go to the ability controller's) and each miss to the bottom of its owner's library.
 */
val ConundrumSphinx = card("Conundrum Sphinx") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Sphinx"
    power = 4
    toughness = 4
    oracleText = "Flying\n" +
        "Whenever this creature attacks, each player chooses a card name. Then each player reveals " +
        "the top card of their library. If the card a player revealed has the name they chose, that " +
        "player puts it into their hand. If it doesn't, that player puts it on the bottom of their library."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Pipeline {
            val (matches, misses, topCards) = forEachPlayerCollecting(Player.ActivePlayerFirst) {
                val chosenName = chooseCardName()
                val top = gather(
                    CardSource.TopOfLibrary(1, Player.You),
                    lookAudience = LookAudience.None
                )
                val (match, miss) = selectAllSplit(
                    from = top,
                    filter = GameObjectFilter.Any.namedFromVariable(chosenName)
                )
                listOf(match, miss, top)
            }
            reveal(topCards)
            run(Effects.ForEachInCollection(matches, Effects.ReturnToHand(EffectTarget.IterationEntity)))
            toLibraryBottom(misses, order = CardOrder.Preserve)
        }
        description = "Whenever this creature attacks, each player chooses a card name. Then each " +
            "player reveals the top card of their library. If the card a player revealed has the name " +
            "they chose, that player puts it into their hand. If it doesn't, that player puts it on " +
            "the bottom of their library."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "51"
        artist = "Michael Komarck"
        imageUri = "https://cards.scryfall.io/normal/front/1/a/1aa1afb9-a2e5-44a1-b2f1-9de75efbbe93.jpg?1783941826"
        ruling(
            "2010-08-15",
            "First the player whose turn it is names a card, then each other player in turn order does " +
                "the same. Then each player reveals the top card of their library at the same time."
        )
        ruling(
            "2010-08-15",
            "If a card a player reveals this way is the card that particular player named, they must put " +
                "it into their hand. Otherwise, they must put it on the bottom of their library, even if " +
                "it's the card a different player named. In no cases can a player leave the revealed card " +
                "on top of their library."
        )
    }
}
