package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val Exhume = card("Exhume") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Each player puts a creature card from their graveyard onto the battlefield."

    spell {
        effect = Effects.Pipeline {
            val (chosen) = forEachPlayerCollecting(Player.ActivePlayerFirst) {
                val creatures = gather(CardSource.FromZone(Zone.GRAVEYARD, Player.You, GameObjectFilter.Creature))
                listOf(
                    chooseExactly(
                        1,
                        from = creatures,
                        prompt = "Choose a creature card from your graveyard to put onto the battlefield",
                        selectedLabel = "Put onto the battlefield",
                    )
                )
            }
            move(chosen, CardDestination.ToZone(Zone.BATTLEFIELD), underOwnersControl = true)
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "134"
        artist = "Carl Critchlow"
        flavorText = "\"Death—an outmoded concept. We sleep, and we change.\"\n—Sitrik, birth priest"
        imageUri = "https://cards.scryfall.io/normal/front/a/8/a88b23ce-ce19-47da-b9f2-055a4d6bdc79.jpg?1783946344"
    }
}
