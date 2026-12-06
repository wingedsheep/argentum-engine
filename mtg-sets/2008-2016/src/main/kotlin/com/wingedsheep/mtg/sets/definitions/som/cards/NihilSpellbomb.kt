package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource

/**
 * Nihil Spellbomb
 * {1}
 * Artifact
 * {T}, Sacrifice this artifact: Exile target player's graveyard.
 * When this artifact is put into a graveyard from the battlefield, you may pay {B}. If you do,
 * draw a card.
 *
 * The refund trigger is `Triggers.self.dies()` — "put into a graveyard from the battlefield" is the
 * same event for a noncreature permanent — so it fires on any trip there, not only the
 * self-sacrifice.
 */
val NihilSpellbomb = card("Nihil Spellbomb") {
    manaCost = "{1}"
    colorIdentity = "B"
    typeLine = "Artifact"
    oracleText = "{T}, Sacrifice this artifact: Exile target player's graveyard.\n" +
        "When this artifact is put into a graveyard from the battlefield, you may pay {B}. If you do, draw a card."

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.MayPay(ManaCost.parse("{B}"), Effects.DrawCards(1))
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.SacrificeSelf)
        val player = target(Targets.Player)
        effect = Effects.Pipeline {
            val graveyard = gather(CardSource.FromZone(Zone.GRAVEYARD, player.asPlayer))
            exile(graveyard, player.asPlayer)
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "187"
        artist = "Franz Vohwinkel"
        imageUri = "https://cards.scryfall.io/normal/front/6/0/603d217b-6375-46fc-992a-8dbd779da1e5.jpg?1783941703"
    }
}
