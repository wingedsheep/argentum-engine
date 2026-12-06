package com.wingedsheep.mtg.sets.definitions.m11.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Overwhelming Stampede
 * {3}{G}{G}
 * Sorcery
 * Until end of turn, creatures you control gain trample and get +X/+X, where X is the greatest
 * power among creatures you control.
 *
 * X is the MAX-power aggregate of your creatures (as Fungal Sprouting reads it), frozen with
 * `storeNumber` before the group loop: per the ruling it is checked once as the spell resolves,
 * so pumping the first creature must not raise X for the ones after it.
 */
val OverwhelmingStampede = card("Overwhelming Stampede") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Until end of turn, creatures you control gain trample and get +X/+X, where X is " +
        "the greatest power among creatures you control."

    spell {
        effect = Effects.Pipeline {
            val x = storeNumber(
                DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature).maxPower()
            )
            run(Effects.ForEachInGroup(
                GroupFilter(GameObjectFilter.Creature.youControl()),
                Effects.GrantKeyword(Keyword.TRAMPLE, EffectTarget.IterationEntity) then
                    Effects.ModifyStats(x.amount, x.amount, EffectTarget.IterationEntity),
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "189"
        artist = "Steven Belledin"
        imageUri = "https://cards.scryfall.io/normal/front/1/d/1d5a46d0-09fe-454c-a920-0343f846b832.jpg?1783941794"

        ruling(
            "2010-08-15",
            "You check the power of your creatures as Overwhelming Stampede resolves. For example, if " +
                "you control a 2/1 creature, a 2/2 creature, a 2/4 creature, a 4/1 creature, a 5/5 " +
                "creature, and a 5/6 creature at that time, each of your creatures gets +5/+5 and " +
                "gains trample until end of turn."
        )
    }
}
