package com.wingedsheep.mtg.sets.definitions.m3c.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.references.Player

val SelectiveObliteration = card("Selective Obliteration") {
    manaCost = "{3}{C}{C}"
    colorIdentity = ""
    typeLine = "Sorcery"
    oracleText = "Each player chooses a color. Then exile each permanent unless it's colorless or it's only the " +
        "color its controller chose."

    spell {
        effect = Effects.Pipeline {
            val doomed = collectFrom(Player.ActivePlayerFirst) {
                runStoringCollection { key ->
                    Effects.ChooseAction(Color.entries.map { color ->
                        val affected = GameObjectFilter.Permanent.notExactlyColors(0) and (
                            GameObjectFilter.Permanent.notExactlyColors(1) or GameObjectFilter.Permanent.notColor(color, fixedColor = true)
                        )
                        EffectChoice(
                            color.name.lowercase(),
                            Effects.GatherInto(CardSource.ControlledPermanents(Player.You, affected), key),
                        )
                    })
                }
            }
            exile(doomed)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "35"
        artist = "Yeong-Hao Han"
        flavorText = "\"I don't know what's worse—that my family was taken, or that I wasn't.\"\n—Elsen, Sea Gate survivor"
        imageUri = "https://cards.scryfall.io/normal/front/f/0/f0c21e73-8db1-4ede-bea5-1dcd4b3cef01.jpg?1783911428"
        ruling("2024-06-07", "For example, say you control a colorless creature, a blue creature, a green creature, and a creature that's both blue and green. No matter what you choose, your colorless creature will not be exiled, and your creature that's both blue and green will be exiled. If you choose blue or green, the creature you control that is only that color will not be exiled. It doesn't matter what anyone else chooses.")
        ruling("2024-06-07", "The colors chosen by players affect only whether or not permanents they control will be exiled. That choice does not affect whether particular permanents controlled by other players will be exiled.")
        ruling("2024-06-07", "Lands have no mana cost, so they are colorless unless an effect states otherwise. The colors of mana that a land can produce do not affect that land's color.")
        ruling("2024-06-07", "Players decide and announce in turn order, starting with the active player, which color they are choosing. Players later in the turn order will know which colors were chosen by players before them.")
        ruling("2024-06-07", "No matter what color any player chooses, all multicolored permanents will be exiled.")
    }
}
