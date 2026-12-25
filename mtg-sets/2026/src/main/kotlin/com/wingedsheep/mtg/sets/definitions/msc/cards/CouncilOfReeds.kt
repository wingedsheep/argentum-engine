package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.LegendRuleDoesNotApplyTo

val CouncilOfReeds = card("Council of Reeds") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Human Scientist Hero"
    power = 2
    toughness = 2
    oracleText = "The \"legend rule\" doesn't apply to creatures you control.\n" +
        "At the beginning of combat on your turn, if you've cast a noncreature spell this turn, create a " +
        "token that's a copy of Council of Reeds."

    staticAbility {
        ability = LegendRuleDoesNotApplyTo(GameObjectFilter.Creature.youControl())
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        interveningIf = Conditions.YouCastSpellsThisTurn(1, GameObjectFilter.Noncreature)
        effect = Effects.CreateTokenCopyOfSelf()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "28"
        artist = "Vlad Petruchik"
        flavorText = "\"Reed Richards of Earth-616, it is time you reached your full potential.\""
        imageUri = "https://cards.scryfall.io/normal/front/a/0/a0d824ea-75d2-4de5-923b-813bba44e80b.jpg?1783903293"
    }
}
