package com.wingedsheep.mtg.sets.definitions.c15.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val WretchedConfluence = card("Wretched Confluence") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Choose three. You may choose the same mode more than once.\n" +
        "• Target player draws a card and loses 1 life.\n" +
        "• Target creature gets -2/-2 until end of turn.\n" +
        "• Return target creature card from your graveyard to your hand."

    spell {
        modal(chooseCount = 3, allowRepeat = true) {
            mode("Target player draws a card and loses 1 life") {
                val player = target(Targets.Player)
                effect = Effects.DrawCards(1, player) then Effects.LoseLife(1, player)
            }
            mode("Target creature gets -2/-2 until end of turn") {
                effect = Effects.ModifyStats(-2, -2, target(TargetFilter.Creature))
            }
            mode("Return target creature card from your graveyard to your hand") {
                effect = Effects.ReturnToHandFromGraveyard(target(TargetFilter.CreatureInYourGraveyard))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "23"
        artist = "Kieran Yanner"
        imageUri = "https://cards.scryfall.io/normal/front/7/4/74f23770-7608-415f-ab46-25b9af2ce7c4.jpg?1783938111"
        ruling("2015-11-04", "If a mode requires a target, you can select that mode only if there’s a legal target available. Ignore the targeting requirements for modes you don’t choose. Each time you select that mode, you can choose a different target, or you can choose the same target.")
        ruling("2015-11-04", "No matter which combination of modes you choose, you always follow the instructions of a Confluence in the order they are written. If the same mode is chosen more than once, you choose their relative order as you cast the spell.")
        ruling("2015-11-04", "If a Confluence is copied, the effect that creates the copy will usually allow you to choose new targets, but you can’t choose new modes.")
        ruling("2015-11-04", "You choose the modes as you cast the spell. Once modes are chosen, they can’t be changed.")
        ruling("2015-11-04", "If all targets for the chosen modes become illegal before the Confluence resolves, the spell won’t resolve and none of its effects will happen. If at least one target is still legal, the spell will resolve but will have no effect on any illegal targets.")
        ruling("2015-11-04", "No player can cast spells or activate abilities in between the modes of a resolving spell.")
    }
}
