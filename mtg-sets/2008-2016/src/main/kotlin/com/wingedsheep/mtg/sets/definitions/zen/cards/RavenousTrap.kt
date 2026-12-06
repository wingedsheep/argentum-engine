package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.SelfAlternativeCost
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Ravenous Trap (Zendikar #109)
 * {2}{B}{B}
 * Instant — Trap
 *
 * If an opponent had three or more cards put into their graveyard from anywhere this turn, you may
 * pay {0} rather than pay this spell's mana cost.
 * Exile target player's graveyard.
 *
 * The trap is a per-opponent test — "an opponent had three or more" — so the graveyard tracker is
 * read as each opponent in turn ([DynamicAmounts.greatestAmongPlayers] rebinds `Player.You`) and
 * the largest compared, rather than summed across opponents. The spell is Bojuka Bog's pipeline.
 */
val RavenousTrap = card("Ravenous Trap") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Instant — Trap"
    oracleText = "If an opponent had three or more cards put into their graveyard from anywhere this turn, " +
        "you may pay {0} rather than pay this spell's mana cost.\n" +
        "Exile target player's graveyard."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.parse("{0}"),
        condition = Conditions.CompareAmounts(
            DynamicAmounts.greatestAmongPlayers(
                DynamicAmounts.cardsPutIntoGraveyardThisTurn(Player.You),
                Player.EachOpponent
            ),
            ComparisonOperator.GTE,
            3
        )
    )

    spell {
        val player = target(Targets.Player)
        effect = Effects.Pipeline {
            val graveyard = gather(CardSource.FromZone(Zone.GRAVEYARD, player.asPlayer))
            exile(graveyard, player.asPlayer)
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "109"
        artist = "Cyril Van Der Haegen"
        imageUri = "https://cards.scryfall.io/normal/front/f/4/f4540013-11f9-4a8b-ad54-61f467f04756.jpg?1783942149"
        ruling("2020-08-07", "To determine the total cost of a spell, start with the mana cost or alternative cost you're paying (such as Ravenous Trap's alternative cost), add any cost increases, then apply any cost reductions. The mana value of the spell remains unchanged, no matter what the total cost to cast it was.")
    }
}
