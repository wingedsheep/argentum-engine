package com.wingedsheep.mtg.sets.definitions.m11.cards

import com.wingedsheep.sdk.core.Step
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
 * Wild Evocation — Magic 2011 #160
 * {5}{R} · Enchantment · Rare
 *
 * At the beginning of each player's upkeep, that player reveals a card at random from their hand.
 * If it's a land card, the player puts it onto the battlefield. Otherwise, the player casts it
 * without paying its mana cost if able.
 *
 * Omen Machine's shape with the card drawn at random from hand instead of off the library: the
 * whole body runs under `ForEachPlayer(Player.TriggeringPlayer)`, so the upkeep player (not Wild
 * Evocation's controller) reveals, gets the land and casts the spell. `chooseRandom(1)` over their
 * hand picks the card; a land is put onto the battlefield (not a land play), a nonland card is cast
 * during resolution via `chooseSpell(required = true)` → `CastFromCollectionWithoutPayingCost` —
 * mandatory, timing ignored. A card that can't be cast (no legal target) stays in hand.
 */
val WildEvocation = card("Wild Evocation") {
    manaCost = "{5}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "At the beginning of each player's upkeep, that player reveals a card at random from their " +
        "hand. If it's a land card, the player puts it onto the battlefield. Otherwise, the player casts it " +
        "without paying its mana cost if able."

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        effect = Effects.ForEachPlayer(
            Player.TriggeringPlayer,
            Effects.Pipeline {
                val hand = gather(CardSource.FromZone(Zone.HAND, Player.You))
                val revealed = chooseRandom(1, from = hand)
                reveal(revealed)
                move(revealed, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You), filter = GameObjectFilter.Land)
                val nonland = filter(revealed, GameObjectFilter.Nonland)
                val spell = chooseSpell(nonland, required = true)
                run(Effects.CastFromCollectionWithoutPayingCost(spell))
            }
        )
        description = "At the beginning of each player's upkeep, that player reveals a card at random from " +
            "their hand. If it's a land card, the player puts it onto the battlefield. Otherwise, the player " +
            "casts it without paying its mana cost if able."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "160"
        artist = "Chippy"
        imageUri = "https://cards.scryfall.io/normal/front/b/3/b39aea56-5c56-4241-81c9-928c3253d7c9.jpg"
    }
}
