package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KnightOfValor = card("Knight of Valor") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Knight"
    power = 2
    toughness = 2
    oracleText = "Flanking (Whenever a creature without flanking blocks this creature, the blocking creature gets " +
        "-1/-1 until end of turn.)\n" +
        "{1}{W}: Each creature without flanking blocking this creature gets -1/-1 until end of turn. " +
        "Activate only once each turn."

    keywords(Keyword.FLANKING)

    activatedAbility {
        cost = Costs.Mana("{1}{W}")
        restrictions = listOf(ActivationRestriction.OncePerTurn)
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.blockingSource().withoutKeyword(Keyword.FLANKING)),
            Effects.ModifyStats(-1, -1, EffectTarget.IterationEntity)
        )
        description = "{1}{W}: Each creature without flanking blocking this creature gets -1/-1 until end of turn. " +
            "Activate only once each turn."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "11"
        artist = "Jeff Miracola"
        imageUri = "https://cards.scryfall.io/normal/front/2/5/25aa80ae-bb17-4e52-a269-efe75cf4c041.jpg?1783947006"
        ruling("2004-10-04", "The second ability is not Flanking and is not removed by an effect that removes Flanking.")
    }
}
