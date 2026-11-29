package com.wingedsheep.mtg.sets.definitions.isd.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EmitLibrarySearchedEventEffect
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Bitterheart Witch
 * {4}{B}
 * Creature — Human Shaman
 * 1/2
 * Deathtouch
 * When this creature dies, you may search your library for a Curse card, put it onto the
 * battlefield attached to target player, then shuffle.
 *
 * The player is targeted when the trigger is put on the stack; the "may" is chosen on resolution.
 * The found Curse enters attached to that player through the move's player host, the same shape as
 * Curse of Misfortunes — it isn't cast, so it doesn't target, and a Curse that couldn't legally
 * enchant the player (protection) stays in the library (CR 303.4i). Searching for a card with a
 * stated quality may find nothing, so the choice is up to one.
 */
val BitterheartWitch = card("Bitterheart Witch") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Shaman"
    power = 1
    toughness = 2
    oracleText = "Deathtouch\nWhen this creature dies, you may search your library for a Curse card, " +
        "put it onto the battlefield attached to target player, then shuffle."

    keywords(Keyword.DEATHTOUCH)

    triggeredAbility {
        trigger = Triggers.self.dies()
        val player = target(Targets.Player)
        effect = Effects.May(
            Effects.Pipeline {
                val curses = gather(
                    CardSource.FromZone(Zone.LIBRARY, Player.You, GameObjectFilter.Enchantment.withSubtype("Curse")),
                    search = true,
                )
                val chosen = chooseUpTo(
                    1,
                    from = curses,
                    prompt = "Choose a Curse card to put onto the battlefield attached to the target player"
                )
                move(chosen, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You), attachTo = player)
                run(Effects.ShuffleLibrary())
                // CR 701.23b — the library was searched whether or not a Curse was found.
                run(EmitLibrarySearchedEventEffect)
            },
            prompt = "Search your library for a Curse card?"
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "88"
        artist = "Karl Kopinski"
        imageUri = "https://cards.scryfall.io/normal/front/c/f/cf2ff2b4-8f40-42c0-af3c-b55bfa8839be.jpg?1783940961"
        ruling(
            "2011-09-22",
            "The Curse must be legally able to enchant the player. For example, if the player has protection " +
                "from red, you couldn't put a red Curse onto the battlefield this way."
        )
    }
}
