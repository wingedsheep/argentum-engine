package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val WakestoneGargoyle = card("Wakestone Gargoyle") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Gargoyle"
    power = 3
    toughness = 4
    oracleText = "Defender, flying\n" +
        "{1}{W}: Creatures you control with defender can attack this turn as though they didn't have " +
        "defender."

    keywords(Keyword.DEFENDER, Keyword.FLYING)

    activatedAbility {
        cost = Costs.Mana("{1}{W}")
        effect = Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Creature.youControl().withKeyword(Keyword.DEFENDER))) {
            Effects.CanAttackDespiteDefenderThisTurn(it)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "21"
        artist = "Jim Murray"
        flavorText = "Its pulsating cry shatters bonds of iron, granite, and servitude."
        imageUri = "https://cards.scryfall.io/normal/front/1/e/1ee52bdb-81a6-45c6-942c-373f1dabc8d8.jpg?1783943441"
        ruling("2006-05-01", "Wakestone Gargoyle’s ability will affect creatures with defender that come under your control after the ability resolves but before you declare attackers (though those creatures still can’t attack unless they have haste).")
        ruling("2006-05-01", "Wakestone Gargoyle’s ability allows itself to attack.")
    }
}
