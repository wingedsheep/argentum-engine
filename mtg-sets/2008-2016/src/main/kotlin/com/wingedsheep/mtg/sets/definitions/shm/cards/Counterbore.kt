package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.namedFromVariable
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.effects.LookAudience
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Counterbore — Shadowmoor #33
 * {3}{U}{U} · Instant
 *
 * Counter target spell. Search its controller's graveyard, hand, and library for all cards with
 * the same name as that spell and exile them. Then that player shuffles.
 *
 * Canonical printing: Shadowmoor, the card's first printing.
 *
 * Invasive Surgery's shape without the delirium gate: the spell's name and controller are
 * snapshotted *before* the counter, while it is still a spell on the stack — once countered it is
 * a card in its owner's graveyard, and a spell cast by a non-owner would read back as its owner's.
 * The countered card is then found by the graveyard search like any other match; when its owner
 * isn't its controller (Commandeer) it sits in a graveyard nobody searches and stays there
 * (ruling). A spell that can't be countered stays on the stack and the search still happens
 * (ruling).
 *
 * The search runs over the snapshot controller ([Effects.ForEachPlayer], so "that player
 * shuffles" is theirs) while Counterbore's controller searches and picks. Thought Hemorrhage's
 * split, per the ruling: graveyard matches are public and all exiled; hand and library matches
 * go through an "any number" pick, since finding hidden cards is optional.
 */
val Counterbore = card("Counterbore") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Counter target spell. Search its controller's graveyard, hand, and library for all " +
        "cards with the same name as that spell and exile them. Then that player shuffles."

    spell {
        target(TargetFilter.SpellOnStack)
        effect = Effects.Pipeline {
            val spell = gather(CardSource.ChosenTargets)
            val spellName = storeCardName(spell)
            val itsController = storePlayer(Player.ControllerOf("target spell"))
            run(Effects.CounterSpell())
            run(
                Effects.ForEachPlayer(
                    itsController.asPlayers,
                    Effects.Pipeline {
                        val named = GameObjectFilter.Any.namedFromVariable(spellName)
                        val inGraveyard = gather(
                            CardSource.FromZone(Zone.GRAVEYARD, player = Player.You, filter = named)
                        )
                        val inHiddenZones = gather(
                            CardSource.FromMultipleZones(
                                zones = listOf(Zone.HAND, Zone.LIBRARY),
                                player = Player.You,
                                filter = named
                            ),
                            search = true,
                            searcher = Player.ControllerOfSource,
                            lookAudience = LookAudience.None
                        )
                        val found = chooseAnyNumber(
                            from = inHiddenZones,
                            chooser = Chooser.SourceController,
                            prompt = "Choose the cards with that name to exile",
                            selectedLabel = "Exile"
                        )
                        exile(inGraveyard)
                        exile(found)
                        run(Effects.ShuffleLibrary())
                    }
                )
            )
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "33"
        artist = "Wayne England"
        imageUri = "https://cards.scryfall.io/normal/front/f/4/f4228b80-d87d-4ebe-ae92-04e4a7d0dc43.jpg?1783942762"
        ruling(
            "2008-05-01",
            "Counterbore has no effect on cards on the battlefield that have the same name as the targeted spell."
        )
        ruling(
            "2008-05-01",
            "The cards you're searching for must be found if they're in the graveyard, because that's a zone " +
                "everyone can see. Finding those cards in the hand and library is optional, though."
        )
        ruling(
            "2008-05-01",
            "In most cases, Counterbore will exile the targeted spell. Its first sentence counters the spell, " +
                "which puts it into its owner's graveyard. Its second sentence then removes it from the " +
                "graveyard. However, there are some exceptions to this, as listed below."
        )
        ruling(
            "2008-05-01",
            "If the spell's controller isn't the same as its owner (due to Commandeer, for example), it won't " +
                "be exiled. The spell is countered and put into its owner's graveyard. Then the spell's " +
                "controller's graveyard, hand, and library are searched."
        )
        ruling(
            "2008-05-01",
            "If the targeted spell can't be countered (it's Vexing Shusher, for example), that spell will " +
                "remain on the stack. Counterbore will continue to resolve. You still get to search for and " +
                "exile all other cards with that name."
        )
    }
}
