package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.OnEnterRun
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Dracoplasm = card("Dracoplasm") {
    manaCost = "{U}{R}"
    colorIdentity = "UR"
    typeLine = "Creature — Shapeshifter"
    power = 0
    toughness = 0
    oracleText = "Flying\n" +
        "As this creature enters, sacrifice any number of creatures. This creature's power becomes the " +
        "total power of those creatures and its toughness becomes their total toughness.\n" +
        "{R}: This creature gets +1/+0 until end of turn."

    keywords(Keyword.FLYING)

    replacementEffect(
        OnEnterRun(Effects.Pipeline {
            val creatures = gather(GameObjectFilter.Creature, player = Player.You, excludeSelf = true)
            val chosen = chooseAnyNumber(creatures, prompt = "Choose creatures to sacrifice")
            val sacrificed = DynamicAmounts.battlefield(Player.You).within(chosen)
            val power = storeNumber(sacrificed.sumPower())
            val toughness = storeNumber(sacrificed.sumToughness())
            sacrifice(chosen)
            run(Effects.SetBasePowerAndToughness(power.amount, toughness.amount, EffectTarget.Self, Duration.Permanent))
        })
    )

    activatedAbility {
        cost = Costs.Mana("{R}")
        effect = Effects.ModifyStats(1, 0, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "266"
        artist = "Andrew Robinson"
        imageUri = "https://cards.scryfall.io/normal/front/3/5/3560556c-f1d3-4d69-afe7-c2a5fa2a5c3d.jpg?1783946609"
    }
}
