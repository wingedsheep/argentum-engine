package com.wingedsheep.mtg.sets.definitions.m10.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.notNamedFromVariable
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.effects.EmitLibrarySearchedEventEffect
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Sphinx Ambassador — Magic 2010 #73
 * {5}{U}{U} · Creature — Sphinx · 5/5
 *
 * The damaged player is [Player.TriggeringPlayer]. You search first (any card — no stated
 * quality, so a card must be found when the library has one, like Praetor's Grasp); only then does
 * the damaged player ([Chooser.TriggeringPlayer]) name a card. The found card is offered for the
 * battlefield only if it is a creature card whose name differs from the named one — otherwise it
 * stays, unrevealed, in the library — and the player shuffles either way.
 */
val SphinxAmbassador = card("Sphinx Ambassador") {
    manaCost = "{5}{U}{U}"
    typeLine = "Creature — Sphinx"
    power = 5
    toughness = 5
    oracleText = "Flying\n" +
        "Whenever this creature deals combat damage to a player, search that player's library for a card, " +
        "then that player chooses a card name. If you searched for a creature card that doesn't have that " +
        "name, you may put it onto the battlefield under your control. Then that player shuffles."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.Pipeline {
            val damaged = Player.TriggeringPlayer
            val library = gather(CardSource.FromZone(Zone.LIBRARY, damaged), search = true)
            val found = chooseExactly(
                1, from = library,
                prompt = "Search that player's library for a card"
            )
            val named = chooseCardName(
                prompt = "Choose a card name",
                chooser = Chooser.TriggeringPlayer
            )
            val eligible = filter(found, GameObjectFilter.Creature.notNamedFromVariable(named))
            val put = chooseUpTo(
                1, from = eligible,
                prompt = "You may put the creature card you found onto the battlefield under your control"
            )
            move(put, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
            run(Effects.ShuffleLibrary(EffectTarget.PlayerRef(damaged)))
            run(EmitLibrarySearchedEventEffect)
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "73"
        artist = "Jim Murray"
        imageUri = "https://cards.scryfall.io/normal/front/b/0/b0937274-d5cb-4790-8c10-804f537c5581.jpg?1783942388"
        ruling(
            "2009-10-01",
            "You may search for any card, not just a creature card. Of course, if you choose a noncreature " +
                "card, you won't be able to put it onto the battlefield no matter what card the player names."
        )
        ruling(
            "2009-10-01",
            "After the player names a card, check if the card you chose has that name. If it doesn't, but it's " +
                "a creature card, you may put it onto the battlefield. If you don't want to put that card onto " +
                "the battlefield, it's not a creature card, or it does have the name the player said, it simply " +
                "stays in that player's library without ever being revealed. The player then shuffles their " +
                "library, including that card."
        )
    }
}
