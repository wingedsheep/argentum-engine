package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.MoveType
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Cleansing Meditation — Torment #3
 * {1}{W}{W} · Sorcery
 *
 * Destroy all enchantments.
 * Threshold — If there are seven or more cards in your graveyard, instead destroy all enchantments,
 * then return all cards in your graveyard destroyed this way to the battlefield.
 *
 * The graveyard is counted before anything is destroyed, so the enchantments themselves can't turn
 * threshold on. "Your graveyard" goes by owner: an enchantment you own comes back to you whoever
 * controlled it, and an opponent's enchantment you controlled doesn't. Any permanent card counts, not
 * only an enchantment card, since it may have been an enchantment only on the battlefield. The cards
 * enter together, so a returning Aura can't enchant one of the others, and one with nothing to enchant
 * stays in the graveyard (CR 303.4f, 303.4g).
 */
val CleansingMeditation = card("Cleansing Meditation") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Destroy all enchantments.\n" +
        "Threshold — If there are seven or more cards in your graveyard, instead destroy all enchantments, " +
        "then return all cards in your graveyard destroyed this way to the battlefield."

    spell {
        effect = Effects.If(
            Conditions.CardsInGraveyardAtLeast(7),
            Effects.Pipeline {
                val enchantments = gather(GameObjectFilter.Enchantment, player = Player.Each)
                val destroyed = moveTracked(
                    enchantments,
                    CardDestination.ToZone(Zone.GRAVEYARD),
                    moveType = MoveType.Destroy,
                )
                val yours = filter(
                    destroyed,
                    GameObjectFilter.Permanent.nontoken().ownedByYou().currentlyIn(Zone.GRAVEYARD),
                )
                move(yours, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
            },
            Effects.DestroyAll(GameObjectFilter.Enchantment),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "3"
        artist = "Ron Spears"
        imageUri = "https://cards.scryfall.io/normal/front/f/d/fd6609ef-71af-4775-affc-34153700c556.jpg?1783945170"
        ruling(
            "2005-08-01",
            "Auras returning to the battlefield can only enchant something that was already on the battlefield. " +
                "An Enchant Enchantment returning to the battlefield can't be placed on an enchantment that is " +
                "also in the process of returning to the battlefield."
        )
        ruling(
            "2004-10-04",
            "Auras returning to the battlefield are placed on any legal permanent of your choice. Doing this does " +
                "not target the permanent. If there is no legal permanent for an Aura, it remains in the graveyard."
        )
    }
}
