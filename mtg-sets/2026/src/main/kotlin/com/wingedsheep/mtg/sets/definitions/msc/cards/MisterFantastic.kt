package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.values.DynamicAmount

val MisterFantastic = card("Mister Fantastic") {
    manaCost = "{2}{U}"
    colorIdentity = "WURG"
    typeLine = "Legendary Creature — Human Scientist Hero"
    power = 2
    toughness = 4
    oracleText = "Reach, vigilance\n" +
        "At the beginning of combat on your turn, if you've cast a noncreature spell this turn, draw a card.\n" +
        "{R}{G}{W}{U}, {T}: Copy target triggered ability you control twice. You may choose new targets " +
        "for the copies."

    keywords(Keyword.REACH, Keyword.VIGILANCE)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        interveningIf = Conditions.YouCastSpellsThisTurn(1, GameObjectFilter.Noncreature)
        effect = Effects.DrawCards(1)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{R}{G}{W}{U}"), Costs.Tap)
        val t = target(TargetFilter.TriggeredAbilityOnStack.youControl())
        effect = Effects.CopyTargetSpellOrAbility(t, DynamicAmount.Fixed(2))
        holdPriority = true
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "2"
        artist = "Gintas Galvanauskas"
        imageUri = "https://cards.scryfall.io/normal/front/f/1/f1d80509-ece1-4b6d-bfe5-c6d003f581cf.jpg?1783903304"
    }
}
