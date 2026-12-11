package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ZoneChangeCause

/**
 * Guerrilla Tactics
 * {1}{R}
 * Instant
 *
 * Guerrilla Tactics deals 2 damage to any target.
 * When a spell or ability an opponent controls causes you to discard this card, it deals 4 damage
 * to any target.
 *
 * - The discard clause is a self-bound discard trigger narrowed to an opponent's spell or ability
 *   ([ZoneChangeCause.DiscardedByOpponentEffect]), the same shape as Psychic Purge and Orvar, the
 *   All-Form. It triggers from the graveyard the card was discarded to; discarding it to pay a cost
 *   or to hand size never fires it (rulings 2004-10-04). The 4 damage is dealt by the card through
 *   its triggered ability, not by a spell.
 */
val GuerrillaTactics = card("Guerrilla Tactics") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Guerrilla Tactics deals 2 damage to any target.\n" +
        "When a spell or ability an opponent controls causes you to discard this card, it deals 4 " +
        "damage to any target."

    spell {
        val any = target(Targets.Any)
        effect = Effects.DealDamage(2, any)
    }

    triggeredAbility {
        trigger = Triggers.self.isDiscarded(cause = ZoneChangeCause.DiscardedByOpponentEffect)
        val any = target(Targets.Any)
        effect = Effects.DealDamage(4, any)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "74a"
        artist = "Randy Asplund-Faith"
        imageUri = "https://cards.scryfall.io/normal/front/5/1/51811f2a-7002-4ba7-98d8-5b09d887975c.jpg?1783947176"

        ruling("2004-10-04", "If it is discarded, the damage done by it is done by this card due to an ability and not by a spell.")
        ruling("2004-10-04", "The second ability will trigger even on an optional discard caused by an opponent.")
        ruling("2004-10-04", "Discarding as a cost to cast a spell will not trigger the ability. Only discarding as an effect will trigger the ability.")
    }
}
