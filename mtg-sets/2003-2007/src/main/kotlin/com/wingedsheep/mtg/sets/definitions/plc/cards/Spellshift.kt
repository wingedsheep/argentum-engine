package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Spellshift
 * {3}{U}
 * Instant
 *
 * Counter target instant or sorcery spell. Its controller reveals cards from the top of their
 * library until they reveal an instant or sorcery card. That player may cast that card without
 * paying its mana cost. Then the player shuffles.
 *
 * Counterbore's shape: the spell's controller is snapshotted before the counter, and the rest runs
 * as that player ([Effects.ForEachPlayer]), so the reveal walks *their* library, the may-cast is
 * *their* decision and *they* cast the hit, and the shuffle is theirs. Nothing is exiled — the
 * revealed cards never leave the library, so a declined hit (or the whole library, when no
 * instant or sorcery is found) is shuffled back in (rulings). A spell that can't be countered
 * stays on the stack and the rest still happens (ruling).
 */
val Spellshift = card("Spellshift") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Counter target instant or sorcery spell. Its controller reveals cards from the top of " +
        "their library until they reveal an instant or sorcery card. That player may cast that card " +
        "without paying its mana cost. Then the player shuffles."

    spell {
        target(TargetFilter.InstantOrSorcerySpellOnStack)
        effect = Effects.Pipeline {
            val itsController = storePlayer(Player.ControllerOf("target spell"))
            run(Effects.CounterSpell())
            run(
                Effects.ForEachPlayer(
                    itsController.asPlayers,
                    Effects.Pipeline {
                        val (hit, revealed) = gatherUntilMatch(GameObjectFilter.InstantOrSorcery, player = Player.You)
                        reveal(revealed)
                        ifNotEmpty(hit) {
                            run(Effects.May(Effects.CastFromCollectionWithoutPayingCost(hit)))
                        }
                        run(Effects.ShuffleLibrary())
                    }
                )
            )
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "47"
        artist = "Stephen Tappin"
        imageUri = "https://cards.scryfall.io/normal/front/f/5/f5c897a6-5835-42ac-8cc7-e8d9fc1e7c77.jpg?1783943160"
        ruling("2007-02-01", "If the targeted spell can’t be countered, it remains on the stack and the rest of Spellshift’s effect continues to happen.")
        ruling("2007-02-01", "If the revealed instant or sorcery card isn’t cast, it gets shuffled back into the library.")
        ruling("2007-02-01", "If there are no instant or sorcery cards in the player’s library, the entire library is revealed and then shuffled.")
    }
}
