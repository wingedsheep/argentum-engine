package com.wingedsheep.mtg.sets.definitions.c15.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val RighteousConfluence = card("Righteous Confluence") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Choose three. You may choose the same mode more than once.\n" +
        "• Create a 2/2 white Knight creature token with vigilance.\n" +
        "• Exile target enchantment.\n" +
        "• You gain 5 life."

    spell {
        modal(chooseCount = 3, allowRepeat = true) {
            mode("Create a 2/2 white Knight creature token with vigilance") {
                effect = Effects.CreateToken(
                    power = 2, toughness = 2,
                    colors = setOf(Color.WHITE),
                    creatureTypes = setOf("Knight"),
                    keywords = setOf(Keyword.VIGILANCE),
                    imageUri = "https://cards.scryfall.io/normal/front/f/b/fb900962-2273-4e13-92c5-e9aced0d322d.jpg?1783938022",
                )
            }
            mode("Exile target enchantment") {
                effect = Effects.Exile(target(TargetFilter.Enchantment))
            }
            mode("You gain 5 life") {
                effect = Effects.GainLife(5)
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "7"
        artist = "Kieran Yanner"
        imageUri = "https://cards.scryfall.io/normal/front/c/a/ca3b9184-938f-4732-977c-8fb094730384.jpg?1783938116"
        ruling("2015-11-04", "If all targets for the chosen modes become illegal before the Confluence resolves, the spell won’t resolve and none of its effects will happen. If at least one target is still legal, the spell will resolve but will have no effect on any illegal targets.")
        ruling("2015-11-04", "You choose the modes as you cast the spell. Once modes are chosen, they can’t be changed.")
        ruling("2015-11-04", "No player can cast spells or activate abilities in between the modes of a resolving spell.")
        ruling("2015-11-04", "If a Confluence is copied, the effect that creates the copy will usually allow you to choose new targets, but you can’t choose new modes.")
        ruling("2015-11-04", "No matter which combination of modes you choose, you always follow the instructions of a Confluence in the order they are written. If the same mode is chosen more than once, you choose their relative order as you cast the spell.")
        ruling("2015-11-04", "If the third mode is chosen multiple times, each of those modes represents a separate life-gaining event. For example, if the third mode is chosen three times, and you control Karlov of the Ghost Council (a creature with the ability “Whenever you gain life, put two +1/+1 counters on Karlov of the Ghost Council.”), Karlov’s ability will trigger three times, for a total of six +1/+1 counters.")
        ruling("2015-11-04", "If a mode requires a target, you can select that mode only if there’s a legal target available. Ignore the targeting requirements for modes you don’t choose. Each time you select that mode, you can choose a different target, or you can choose the same target.")
    }
}
