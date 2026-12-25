package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Supertype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.CopyExceptions
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val LokiLordOfMisrule = card("Loki, Lord of Misrule") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — God Sorcerer Villain"
    power = 3
    toughness = 4
    oracleText = "{U}, {T}: Choose target creature you control. Each creature you control other than the chosen " +
        "creature becomes a copy of that creature until end of turn, except it isn't legendary. Activate " +
        "only as a sorcery."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{U}"), Costs.Tap)
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.EachPermanentBecomesCopyOfTarget(
            target = t,
            filter = GroupFilter.AllCreaturesYouControl,
            excludeTarget = true,
            duration = Duration.EndOfTurn,
            exceptions = CopyExceptions(removedSupertypes = setOf(Supertype.LEGENDARY)),
        )
        timing = TimingRule.SorcerySpeed
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "628"
        artist = "Toni Infante"
        flavorText = "\"What a grim place Asgard would be without me. Absent chaos, there is but tedium.\""
        imageUri = "https://cards.scryfall.io/normal/front/3/6/3636ecb1-8bb9-49aa-a40b-c0d0b3b71158.jpg?1783903072"
    }
}
