package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EmitLibrarySearchedEventEffect
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Thada Adel, Acquisitor — Worldwake #40
 * {1}{U}{U} · Legendary Creature — Merfolk Rogue · 2/2
 *
 * Oracle errata: the printed "for as long as that card remains exiled" is now "Until end of turn".
 *
 * The damaged player is [Player.TriggeringPlayer]. The search names a card type, so finding one is
 * optional (up to one artifact card); the library is searched and shuffled either way (2010-03-01).
 */
val ThadaAdelAcquisitor = card("Thada Adel, Acquisitor") {
    manaCost = "{1}{U}{U}"
    typeLine = "Legendary Creature — Merfolk Rogue"
    power = 2
    toughness = 2
    oracleText = "Islandwalk (This creature can't be blocked as long as defending player controls an Island.)\n" +
        "Whenever Thada Adel deals combat damage to a player, search that player's library for an artifact card " +
        "and exile it. Then that player shuffles. Until end of turn, you may play that card."

    keywords(Keyword.ISLANDWALK)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.Pipeline {
            val damaged = Player.TriggeringPlayer
            val library = gather(CardSource.FromZone(Zone.LIBRARY, damaged), search = true)
            val found = chooseUpTo(
                1, from = library,
                filter = GameObjectFilter.Artifact,
                prompt = "Search for an artifact card to exile"
            )
            val exiled = moveTracked(found, CardDestination.ToZone(Zone.EXILE, damaged))
            run(Effects.ShuffleLibrary(EffectTarget.PlayerRef(damaged)))
            run(EmitLibrarySearchedEventEffect)
            run(Effects.GrantMayPlayFromExile(exiled, expiry = MayPlayExpiry.EndOfTurn))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "40"
        artist = "Andrew Robinson"
        imageUri = "https://cards.scryfall.io/normal/front/3/b/3bfcbeab-7a1e-4dcf-99bf-98f42c2b6a6f.jpg?1783942061"
        ruling(
            "2010-03-01",
            "When the triggered ability resolves, you must search that player's library (and they must shuffle it) " +
                "even if there are no artifact cards in it or you choose not to find one."
        )
        ruling(
            "2010-03-01",
            "The exiled card is played using the normal timing rules for an artifact, as well as any other " +
                "applicable restrictions. For example, you can't play the card during your combat phase unless it " +
                "has flash. Similarly, if the exiled card is an artifact land, you can't play it if you've already " +
                "played a land that turn. If it's a nonland card, you'll have to pay its mana cost. The only thing " +
                "that's different is you're playing it from the exile zone."
        )
        ruling("2010-03-01", "If you don't play the card before the turn ends, it simply remains exiled.")
    }
}
