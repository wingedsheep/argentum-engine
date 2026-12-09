package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EmitLibrarySearchedEventEffect
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Clarion Ultimatum — {G}{G}{W}{W}{W}{U}{U} Sorcery (ALA #163).
 *
 * The five permanents are chosen on resolution, not targeted; with fewer than five you choose all of
 * them (the selection auto-takes every permanent then). Each chosen permanent gets its own pick of
 * up to one permanent card sharing its *projected* name — declining a pick is the "you may". The
 * loop hands each pick everything earlier picks already took, so two chosen Plains find two
 * different Plains. Nothing moves until every pick is made: the found cards enter tapped together,
 * then you shuffle once. It is one search (2008-10-01 ruling) — the library doesn't change between
 * picks, so each pick sees the same cards — and the searched event fires once.
 */
val ClarionUltimatum = card("Clarion Ultimatum") {
    manaCost = "{G}{G}{W}{W}{W}{U}{U}"
    typeLine = "Sorcery"
    oracleText = "Choose five permanents you control. For each of those permanents, you may search your " +
        "library for a card with the same name as that permanent. Put those cards onto the battlefield " +
        "tapped, then shuffle."

    spell {
        effect = Effects.Pipeline {
            val yours = gather(GameObjectFilter.Permanent, player = Player.You)
            val chosen = chooseExactly(
                5,
                from = yours,
                prompt = "Choose five permanents you control",
                useTargetingUI = true
            )
            val found = forEachInCollectionAccumulating(chosen) { soFar ->
                // A non-permanent card sharing the name (an Illusion token finding Illusion // Reality)
                // can't be put onto the battlefield, so only permanent cards are offered.
                val sameName = gather(
                    CardSource.FromZone(
                        Zone.LIBRARY,
                        Player.You,
                        GameObjectFilter.Permanent.sharingNameWith(EffectTarget.IterationEntity)
                    ),
                    search = true
                )
                chooseUpTo(
                    1,
                    from = exclude(sameName, soFar),
                    prompt = "You may search for a card with the same name as this permanent"
                )
            }
            run(EmitLibrarySearchedEventEffect)
            move(found, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You, ZonePlacement.Tapped))
            run(Effects.ShuffleLibrary())
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "163"
        artist = "Michael Komarck"
        flavorText = "Be worthy of a single blessing, and many more will follow."
        imageUri = "https://cards.scryfall.io/normal/front/3/9/39e8bf21-0baf-4ee9-b224-b9eee50df280.jpg?1783942547"
        ruling(
            "2008-10-01",
            "This spell has no targets. You don't choose five permanents you control until Clarion Ultimatum " +
                "resolves. If you control fewer than five permanents at that time, choose each permanent you do control."
        )
        ruling(
            "2008-10-01",
            "The five permanents you choose must all be different. However, some of them may have the same name as " +
                "one another. For example, you may choose two Empyrial Archangels and three Plains. If you do, you " +
                "search your library for up to two more Empyrial Archangels and up to three more Plains and put them " +
                "onto the battlefield tapped."
        )
        ruling(
            "2008-10-01",
            "If you choose a permanent whose name has been changed by an effect (for example, a Clone that's copying " +
                "another creature), you'll search for a card with the new name, not one with the original name. Note " +
                "that changing a land's subtype doesn't change its name."
        )
        ruling(
            "2008-10-01",
            "If you choose a permanent with no name, such as a face-down creature, no card in your library can be " +
                "found with that name."
        )
        ruling(
            "2008-10-01",
            "You make just one search. (This could matter for cards like Aven Mindcensor, for example.)"
        )
        ruling(
            "2008-10-01",
            "The cards all enter at the same time. If one of the cards that's entering is an Aura, it must enter " +
                "attached to a permanent already on the battlefield. It can't enter attached to another permanent " +
                "entering via Clarion Ultimatum. If an Aura can't enter this way, it remains in your library."
        )
        ruling(
            "2008-10-01",
            "If you find a card that isn't a permanent card while searching (for example, you chose an Illusion token " +
                "and find the split card Illusion/Reality), that card remains in your library."
        )
    }
}
