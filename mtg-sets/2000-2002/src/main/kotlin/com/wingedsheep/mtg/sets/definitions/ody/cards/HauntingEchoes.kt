package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Haunting Echoes — Odyssey #142
 * {3}{B}{B} · Sorcery
 *
 * Exile all cards from target player's graveyard other than basic land cards. For each card exiled
 * this way, search that player's library for all cards with the same name as that card and exile
 * them. Then that player shuffles.
 *
 * "Exiled this way" is the set `moveTracked` records — a card a replacement kept out of exile
 * starts no search. The loop then visits each exiled card ([EffectTarget.IterationEntity]) and
 * searches the target player's library for its name. The library is a hidden zone, so the searcher
 * may leave any of the matches behind (the 2009-10-01 ruling): every search is an "any number"
 * pick. The shuffle happens once, after every search, even when nothing was exiled.
 */
val HauntingEchoes = card("Haunting Echoes") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Exile all cards from target player's graveyard other than basic land cards. For each " +
        "card exiled this way, search that player's library for all cards with the same name as that " +
        "card and exile them. Then that player shuffles."

    spell {
        target(Targets.Player)
        effect = Effects.Pipeline {
            val graveyard = gather(
                CardSource.FromZone(Zone.GRAVEYARD, Player.TargetPlayer, GameObjectFilter.Any.nonbasic()),
                name = "echoesGraveyard"
            )
            val exiled = moveTracked(graveyard, CardDestination.ToZone(Zone.EXILE), name = "echoesExiled")
            run(
                Effects.ForEachInCollection(
                    exiled,
                    Effects.Pipeline {
                        val sameName = gather(
                            CardSource.FromZone(
                                Zone.LIBRARY,
                                Player.TargetPlayer,
                                GameObjectFilter.Any.sharingNameWith(EffectTarget.IterationEntity)
                            ),
                            search = true,
                            name = "echoesSameName"
                        )
                        val toExile = chooseAnyNumber(
                            from = sameName,
                            prompt = "Choose any number of cards with that name to exile",
                            selectedLabel = "Exile",
                            showAllCards = true,
                            alwaysPrompt = true,
                            name = "echoesToExile"
                        )
                        exile(toExile, owner = Player.TargetPlayer)
                    }
                )
            )
            run(Effects.ShuffleLibrary(target = EffectTarget.PlayerRef(Player.TargetPlayer)))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "142"
        artist = "Arnie Swekel"
        imageUri = "https://cards.scryfall.io/normal/front/a/c/aca4c571-48b8-4150-93f8-4cb5c8e797c4.jpg?1783945244"
        ruling(
            "2009-10-01",
            "While you're searching the player's library, you don't have to find all the cards with the same " +
                "name as an exiled card if you don't want to. You can leave any number of them in that " +
                "player's library."
        )
    }
}
