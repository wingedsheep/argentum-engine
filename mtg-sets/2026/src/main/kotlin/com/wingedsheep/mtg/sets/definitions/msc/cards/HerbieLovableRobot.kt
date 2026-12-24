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
import com.wingedsheep.sdk.scripting.TimingRule

val HerbieLovableRobot = card("H.E.R.B.I.E., Lovable Robot") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Legendary Artifact Creature — Robot Scout"
    power = 1
    toughness = 1
    oracleText = "Flying\n" +
        "At the beginning of combat on your turn, if you've cast a noncreature spell this turn, surveil 1.\n" +
        "{T}: Add {C}.\n" +
        "{1}, {T}: Add one mana of any color."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        interveningIf = Conditions.YouCastSpellsThisTurn(1, GameObjectFilter.Noncreature)
        effect = Effects.Surveil(1)
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap)
        effect = Effects.AddAnyColorMana()
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "106"
        artist = "Nanna Marie Steffensen"
        imageUri = "https://cards.scryfall.io/normal/front/5/e/5e2f9f4c-dbdd-4da6-b08f-1f4d3fcb1328.jpg?1783903259"
    }
}
