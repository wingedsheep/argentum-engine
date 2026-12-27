package com.wingedsheep.mtg.sets.definitions.cns.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val WoodvineElemental = card("Woodvine Elemental") {
    manaCost = "{4}{G}{W}"
    colorIdentity = "GW"
    typeLine = "Creature — Elemental"
    power = 4
    toughness = 4
    oracleText = "Trample\n" +
        "Parley — Whenever this creature attacks, each player reveals the top card of their library. For each nonland card revealed this way, attacking creatures you control get +1/+1 until end of turn. Then each player draws a card."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Pipeline {
            val cards = collectFrom(Player.Each) {
                gather(CardSource.TopOfLibrary(1), revealed = true)
            }
            val nonlands = filter(cards, GameObjectFilter.Nonland)
            run(Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Creature.youControl().attacking())) {
                Effects.ModifyStats(nonlands.count, nonlands.count, it)
            })
            run(Effects.DrawCards(1, EffectTarget.PlayerRef(Player.Each)))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "52"
        artist = "Mike Bierek"
        imageUri = "https://cards.scryfall.io/normal/front/8/a/8acdb147-2339-4c55-b4f6-6a79679f2040.jpg?1783939370"
        ruling("2014-05-29", "Except in some very rare cases, the card each player draws will be the card revealed from the top of their library.")
    }
}
