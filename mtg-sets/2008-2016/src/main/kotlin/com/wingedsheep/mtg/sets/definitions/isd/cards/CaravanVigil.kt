package com.wingedsheep.mtg.sets.definitions.isd.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EmitLibrarySearchedEventEffect
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Caravan Vigil
 * {G}
 * Sorcery
 * Search your library for a basic land card, reveal it, put it into your hand, then shuffle.
 * Morbid — You may put that card onto the battlefield instead of putting it into your hand if a
 * creature died this turn.
 *
 * Morbid is checked as the spell resolves; the battlefield option is only offered when a land
 * was actually found.
 */
val CaravanVigil = card("Caravan Vigil") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Search your library for a basic land card, reveal it, put it into your hand, then shuffle.\n" +
        "Morbid — You may put that card onto the battlefield instead of putting it into your hand if a creature died this turn."

    spell {
        effect = Effects.Pipeline {
            val library = gather(CardSource.FromZone(Zone.LIBRARY, Player.You, GameObjectFilter.BasicLand), search = true)
            val found = chooseUpTo(1, from = library, prompt = "Search your library for a basic land card")
            reveal(found, fromZone = Zone.LIBRARY)
            ifNotEmpty(found) {
                val toHand = Effects.Pipeline { toHand(found) }
                run(Effects.If(
                    condition = Conditions.CreatureDiedThisTurn,
                    then = Effects.May(
                        effect = Effects.Pipeline {
                            move(found, CardDestination.ToZone(Zone.BATTLEFIELD))
                        },
                        otherwise = toHand,
                        prompt = "Put the revealed basic land onto the battlefield instead of into your hand?"
                    ),
                    otherwise = toHand
                ))
            }
            run(Effects.ShuffleLibrary())
            run(EmitLibrarySearchedEventEffect)
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "173"
        artist = "Drew Baker"
        imageUri = "https://cards.scryfall.io/normal/front/9/a/9a8dfb98-a975-41bf-8aac-c0001c9ddaa7.jpg?1783940922"
        ruling("2011-09-22", "You can choose to put the basic land card into your hand even if a creature died the turn you cast Caravan Vigil.")
    }
}
