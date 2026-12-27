package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PiruTheVolatile = card("Piru, the Volatile") {
    manaCost = "{2}{R}{R}{W}{W}{B}{B}"
    colorIdentity = "BRW"
    typeLine = "Legendary Creature — Elder Dragon"
    power = 7
    toughness = 7
    oracleText = "Flying, lifelink\n" +
        "At the beginning of your upkeep, sacrifice Piru unless you pay {R}{W}{B}.\n" +
        "When Piru dies, it deals 7 damage to each nonlegendary creature."

    keywords(Keyword.FLYING, Keyword.LIFELINK)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.PayOrSuffer(Costs.pay.Mana("{R}{W}{B}"), Effects.SacrificeTarget(EffectTarget.Self))
    }

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Patterns.Group.dealDamageToAll(7, GroupFilter(GameObjectFilter.Creature.nonlegendary()))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "207"
        artist = "Greg Staples"
        flavorText = "Chasms of dueling energies course within her."
        imageUri = "https://cards.scryfall.io/normal/front/6/e/6e82d946-1efb-4253-84ab-93c88d2d1d84.jpg?1783926812"
        ruling("2021-06-18", "Because Piru had lifelink when it was on the battlefield, you will gain life equal to the damage it deals as its last triggered ability resolves.")
    }
}
