package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.SelfAlternativeCost
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Cobra Trap (Zendikar #160)
 * {4}{G}{G}
 * Instant — Trap
 *
 * If a noncreature permanent under your control was destroyed this turn by a spell or ability an
 * opponent controlled, you may pay {G} rather than pay this spell's mana cost.
 * Create four 1/1 green Snake creature tokens.
 */
val CobraTrap = card("Cobra Trap") {
    manaCost = "{4}{G}{G}"
    colorIdentity = "G"
    typeLine = "Instant — Trap"
    oracleText = "If a noncreature permanent under your control was destroyed this turn by a spell or ability an opponent controlled, you may pay {G} rather than pay this spell's mana cost.\n" +
        "Create four 1/1 green Snake creature tokens."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.parse("{G}"),
        condition = Conditions.PermanentDestroyedThisTurn(
            GameObjectFilter.NoncreaturePermanent,
            player = Player.You,
            destroyedBy = Player.EachOpponent
        )
    )

    spell {
        effect = Effects.CreateToken(
            count = 4,
            power = 1,
            toughness = 1,
            colors = setOf(Color.GREEN),
            creatureTypes = setOf("Snake")
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "160"
        artist = "Scott Chou"
        imageUri = "https://cards.scryfall.io/normal/front/8/a/8a4e2966-c163-4e02-a315-4fe66e482884.jpg?1783942137"
        ruling("2009-10-01", "You may ignore a Trap's alternative cost condition and simply cast it for its normal mana cost. This is true even if its alternative cost condition has been met.")
        ruling("2009-10-01", "Casting a Trap by paying its alternative cost doesn't change its mana cost or mana value. The only difference is the cost you actually pay.")
        ruling("2009-10-01", "Effects that increase or reduce the cost to cast a Trap will apply to whichever cost you chose to pay.")
        ruling("2009-10-01", "A spell or ability destroys a permanent only if that spell or ability specifically contains the word \"destroy\" in its text. If a spell or ability an opponent controls exiles a noncreature permanent you control, causes you to sacrifice a noncreature permanent, removes all loyalty counters from a planeswalker you control, or causes an ability you control to trigger (and then that ability destroys a permanent you control), Cobra Trap's alternative cost condition hasn't been met.")
    }
}
