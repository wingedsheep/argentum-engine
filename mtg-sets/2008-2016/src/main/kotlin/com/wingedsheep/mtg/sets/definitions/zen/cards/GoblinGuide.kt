package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Goblin Guide
 * {R}
 * Creature — Goblin Scout
 * 2/2
 * Haste
 * Whenever this creature attacks, defending player reveals the top card of their library. If it's a
 * land card, that player puts it into their hand.
 *
 * The defending player's top card is gathered and revealed; only a land is moved (to that player's
 * hand) — a nonland card stays where it is, on top of their library.
 */
val GoblinGuide = card("Goblin Guide") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Scout"
    power = 2
    toughness = 2
    oracleText = "Haste\n" +
        "Whenever this creature attacks, defending player reveals the top card of their library. " +
        "If it's a land card, that player puts it into their hand."

    keywords(Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(DynamicAmounts.fixed(1), Player.DefendingPlayer))
            reveal(top)
            val (lands, _) = filterSplit(top, GameObjectFilter.Land)
            toHand(lands, Player.DefendingPlayer)
        }
        description = "Whenever this creature attacks, defending player reveals the top card of their " +
            "library. If it's a land card, that player puts it into their hand."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "126"
        artist = "Warren Mahy"
        flavorText = "\"I've been all over this world. I even remember some of those places.\""
        imageUri = "https://cards.scryfall.io/normal/front/b/2/b2e2a777-0705-4a37-937d-c6e020ebc0f0.jpg?1783942145"
    }
}
