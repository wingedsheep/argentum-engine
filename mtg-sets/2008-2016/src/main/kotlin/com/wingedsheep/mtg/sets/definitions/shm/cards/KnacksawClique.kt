package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource

/**
 * Knacksaw Clique
 * {3}{U}
 * Creature — Faerie Rogue
 * 1 / 4
 *
 * Flying
 * {1}{U}, {Q}: Target opponent exiles the top card of their library. Until end of turn, you may
 * play that card. ({Q} is the untap symbol.)
 *
 * - `{Q}` is [Costs.Untap]: the Clique must already be tapped, and it's gated by summoning sickness.
 * - "Play" (not "cast"), so a land exiled this way may be played with an available land drop —
 *   `nonLandOnly` stays false. The permission expires at end of turn; the card stays exiled.
 */
val KnacksawClique = card("Knacksaw Clique") {
    manaCost = "{3}{U}"
    typeLine = "Creature — Faerie Rogue"
    power = 1
    toughness = 4
    oracleText = "Flying\n" +
        "{1}{U}, {Q}: Target opponent exiles the top card of their library. Until end of turn, " +
        "you may play that card. ({Q} is the untap symbol.)"

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{U}"), Costs.Untap)
        val opponent = target(Targets.Opponent)
        effect = Effects.Pipeline {
            val exiled = gather(CardSource.TopOfLibrary(1, opponent.asPlayer))
            exile(exiled, opponent.asPlayer)
            run(Effects.GrantMayPlayFromExile(from = exiled))
        }
        description = "{1}{U}, {Q}: Target opponent exiles the top card of their library. " +
            "Until end of turn, you may play that card."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "42"
        artist = "Steven Belledin"
        flavorText = "Most of the Knacksaw clique's skills were hewn from the minds of others."
        imageUri = "https://cards.scryfall.io/normal/front/2/2/22353590-f248-460e-a1a5-0b7431a4c82d.jpg?1783942760"
        ruling("2008-05-01", "The exiled card is played using the normal timing rules for its card type, as well as any other applicable restrictions such as \"Cast [this card] only during combat.\" For example, you can't play the card during an opponent's turn unless it's an instant or has flash. Similarly, if the exiled card is a land, you can't play it if you've already played a land that turn. If it's a nonland card, you'll have to pay its mana cost. The only thing that's different is you're playing it from the Exile zone.")
        ruling("2008-05-01", "If you don't play the exiled card that turn, it remains exiled but you can't play it.")
    }
}
