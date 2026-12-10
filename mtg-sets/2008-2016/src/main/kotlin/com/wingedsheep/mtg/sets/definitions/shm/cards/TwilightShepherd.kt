package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Twilight Shepherd
 * {3}{W}{W}{W}
 * Creature — Angel
 * 5/5
 *
 * Flying, vigilance
 * When this creature enters, return to your hand all cards in your graveyard that were put there
 * from the battlefield this turn.
 * Persist
 *
 * - The ETB is Faith's Reward's gather (your graveyard, from-the-battlefield-this-turn marker) with
 *   the destination swapped to hand. "All cards" rather than "permanent cards": anything put into a
 *   graveyard from the battlefield is a permanent card, so [GameObjectFilter.Any] is exact.
 * - Persist is engine-live via [Keyword.PERSIST]; a persisted Shepherd re-enters and its ETB returns
 *   whatever died alongside it.
 */
val TwilightShepherd = card("Twilight Shepherd") {
    manaCost = "{3}{W}{W}{W}"
    typeLine = "Creature — Angel"
    power = 5
    toughness = 5
    oracleText = "Flying, vigilance\n" +
        "When this creature enters, return to your hand all cards in your graveyard that were put " +
        "there from the battlefield this turn.\n" +
        "Persist (When this creature dies, if it had no -1/-1 counters on it, return it to the " +
        "battlefield under its owner's control with a -1/-1 counter on it.)"

    keywords(Keyword.FLYING, Keyword.VIGILANCE, Keyword.PERSIST)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val fallen = gather(
                CardSource.FromZone(
                    zone = Zone.GRAVEYARD,
                    player = Player.You,
                    filter = GameObjectFilter.Any.putIntoGraveyardFromBattlefieldThisTurn(),
                )
            )
            move(fallen, CardDestination.ToZone(Zone.HAND))
        }
        description = "When this creature enters, return to your hand all cards in your graveyard " +
            "that were put there from the battlefield this turn."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "25"
        artist = "Jason Chan"
        imageUri = "https://cards.scryfall.io/normal/front/1/1/119c24ba-4d1d-48ca-bc1c-ea0ed087de80.jpg"
    }
}
