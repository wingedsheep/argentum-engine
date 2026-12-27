package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.graft
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val CytoplastManipulator = card("Cytoplast Manipulator") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Wizard Mutant"
    power = 0
    toughness = 0
    oracleText = "Graft 2 (This creature enters with two +1/+1 counters on it. Whenever another creature enters, " +
        "you may move a +1/+1 counter from this creature onto it.)\n" +
        "{U}, {T}: Gain control of target creature with a +1/+1 counter on it for as long as this creature " +
        "remains on the battlefield."

    graft(2)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{U}"), Costs.Tap)
        val creature = target(TargetFilter.Creature.withCounter(CounterType.PLUS_ONE_PLUS_ONE))
        effect = Effects.GainControl(creature, Duration.WhileSourceOnBattlefield())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "23"
        artist = "Dan Murayama Scott"
        imageUri = "https://cards.scryfall.io/normal/front/c/f/cfb6b06d-b132-44e9-a743-61187afb6152.jpg?1783943439"
        ruling("2006-05-01", "The control change lasts as long as Cytoplast Manipulator is on the battlefield. It doesn't end if the creature loses all its +1/+1 counters, it stops being a creature, or if Cytoplast Manipulator becomes untapped.")
        ruling("2006-05-01", "If the ability is activated and Cytoplast Manipulator leaves the battlefield before it resolves, the ability does nothing. The target creature will remain under its current controller's control.")
    }
}
