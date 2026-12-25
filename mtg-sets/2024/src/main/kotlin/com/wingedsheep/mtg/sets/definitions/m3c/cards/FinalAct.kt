package com.wingedsheep.mtg.sets.definitions.m3c.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FinalAct = card("Final Act") {
    manaCost = "{4}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Choose one or more —\n" +
        "• Destroy all creatures.\n" +
        "• Destroy all planeswalkers.\n" +
        "• Destroy all battles.\n" +
        "• Exile all graveyards.\n" +
        "• Each opponent loses all counters."

    spell {
        modal(chooseCount = 5, minChooseCount = 1) {
            mode("Destroy all creatures") {
                effect = Effects.DestroyAll(GameObjectFilter.Creature)
            }
            mode("Destroy all planeswalkers") {
                effect = Effects.DestroyAll(GameObjectFilter.Planeswalker)
            }
            mode("Destroy all battles") {
                effect = Effects.DestroyAll(GameObjectFilter.Battle)
            }
            mode("Exile all graveyards") {
                effect = Effects.ForEachPlayer(Player.Each, Effects.Pipeline {
                        val graveyard = gather(CardSource.FromZone(Zone.GRAVEYARD, Player.You))
                        exile(graveyard)
                    })
            }
            mode("Each opponent loses all counters") {
                effect = Effects.ForEachPlayer(Player.EachOpponent, Effects.RemoveAllCounters(EffectTarget.Controller))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "52"
        artist = "Nils Hamm"
        imageUri = "https://cards.scryfall.io/normal/front/3/c/3ce94036-a20f-486a-a301-64928dcc0ac7.jpg?1783911423"
        ruling("2024-06-07", "Counters that players could have include energy counters, experience counters, poison counters, rad counters, and ticket counters.")
        ruling("2024-06-07", "If you choose more than one mode for Final Act, you perform the actions in the order written.")
    }
}
