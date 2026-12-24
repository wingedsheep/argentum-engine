package com.wingedsheep.mtg.sets.definitions.c15.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val VerdantConfluence = card("Verdant Confluence") {
    manaCost = "{4}{G}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Choose three. You may choose the same mode more than once.\n" +
        "• Put two +1/+1 counters on target creature.\n" +
        "• Return target permanent card from your graveyard to your hand.\n" +
        "• Search your library for a basic land card, put it onto the battlefield tapped, then shuffle."

    spell {
        modal(chooseCount = 3, allowRepeat = true) {
            mode("Put two +1/+1 counters on target creature") {
                effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 2, target(TargetFilter.Creature))
            }
            mode("Return target permanent card from your graveyard to your hand") {
                effect = Effects.ReturnToHandFromGraveyard(target(TargetFilter.PermanentInYourGraveyard))
            }
            mode("Search your library for a basic land card, put it onto the battlefield tapped, then shuffle") {
                effect = Patterns.Library.searchLibrary(
                    filter = GameObjectFilter.BasicLand,
                    destination = SearchDestination.BATTLEFIELD,
                    entersTapped = true,
                    shuffleAfter = true,
                )
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "40"
        artist = "Kieran Yanner"
        imageUri = "https://cards.scryfall.io/normal/front/d/a/dada0427-aade-437f-bfca-410347f9ebe1.jpg?1783938108"
        ruling("2015-11-04", "If a Confluence is copied, the effect that creates the copy will usually allow you to choose new targets, but you can't choose new modes.")
        ruling("2015-11-04", "No player can cast spells or activate abilities in between the modes of a resolving spell.")
        ruling("2015-11-04", "No matter which combination of modes you choose, you always follow the instructions of a Confluence in the order they are written. If the same mode is chosen more than once, you choose their relative order as you cast the spell.")
        ruling("2015-11-04", "If a mode requires a target, you can select that mode only if there's a legal target available. Ignore the targeting requirements for modes you don't choose. Each time you select that mode, you can choose a different target, or you can choose the same target.")
        ruling("2015-11-04", "If all targets for the chosen modes become illegal before the Confluence resolves, the spell won't resolve and none of its effects will happen. If at least one target is still legal, the spell will resolve but will have no effect on any illegal targets.")
        ruling("2015-11-04", "You choose the modes as you cast the spell. Once modes are chosen, they can't be changed.")
        ruling("2023-07-28", "A permanent card is an artifact, battle, creature, enchantment, land, or planeswalker card.")
    }
}
