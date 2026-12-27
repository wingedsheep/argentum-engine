package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.plus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.RepeatCondition

val RallyTheHorde = card("Rally the Horde") {
    manaCost = "{5}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Exile the top card of your library. Exile the top card of your library. Exile the top card of your library. If the last card exiled isn't a land card, repeat this process. Create a 1/1 red Warrior creature token for each nonland card exiled this way."

    spell {
        effect = Effects.Pipeline {
            // Test only the third exile of each pass, but count nonlands in all three positions.
            val batches = repeatCollecting(repeatWhile = { pass ->
                RepeatCondition.WhileCondition(Conditions.CollectionContainsMatch(pass.last(), GameObjectFilter.Nonland))
            }) {
                List(3) {
                    val top = gather(CardSource.TopOfLibrary(1))
                    moveTracked(top, CardDestination.ToZone(Zone.EXILE))
                }
            }
            val warriors = batches.map { filter(it, GameObjectFilter.Nonland).count }.reduce { a, b -> a + b }
            run(Effects.CreateToken(
                count = warriors, power = 1, toughness = 1,
                colors = setOf(Color.RED), creatureTypes = setOf("Warrior"),
                imageUri = "https://cards.scryfall.io/normal/front/7/e/7edc0515-a130-45a7-aa09-0e23bba41587.jpg?1783906783"
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "110"
        artist = "Paolo Parente"
        imageUri = "https://cards.scryfall.io/normal/front/b/2/b292a8d2-44b1-4c20-8035-0f5912cc09a4.jpg?1783944145"
    }
}
