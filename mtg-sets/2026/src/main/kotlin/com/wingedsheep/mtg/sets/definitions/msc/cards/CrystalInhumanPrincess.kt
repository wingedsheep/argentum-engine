package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.ManaColorSet

val CrystalInhumanPrincess = card("Crystal, Inhuman Princess") {
    manaCost = "{1}{R}{G}"
    colorIdentity = "WURG"
    typeLine = "Legendary Creature — Inhuman Noble Hero"
    power = 2
    toughness = 3
    oracleText = "Flying\n" +
        "Whenever you cast a noncreature spell, Crystal deals X damage to each opponent, where X is the " +
        "number of colors that spell is.\n" +
        "{T}: Add {R}, {G}, {W}, or {U}."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Noncreature)
        effect = Effects.DealDamage(DynamicAmounts.colorCountOf(EffectTarget.TriggeringEntity), EffectTarget.PlayerRef(Player.EachOpponent))
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddManaOfChoice(ManaColorSet.Specific(setOf(Color.RED, Color.GREEN, Color.WHITE, Color.BLUE)))
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "80"
        artist = "Darius Zablockis"
        flavorText = "\"Attilan can't stay hidden forever. It's time we showed them how fantastic we are.\""
        imageUri = "https://cards.scryfall.io/normal/front/1/e/1e9aec49-08d7-4fc8-87dd-69ab8910688a.jpg?1783981173"
    }
}
