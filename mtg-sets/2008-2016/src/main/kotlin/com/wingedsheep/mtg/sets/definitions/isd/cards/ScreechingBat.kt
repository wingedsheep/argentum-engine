package com.wingedsheep.mtg.sets.definitions.isd.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

private val ScreechingBatFront = card("Screeching Bat") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Bat"
    power = 2
    toughness = 2
    oracleText = "Flying\nAt the beginning of your upkeep, you may pay {2}{B}{B}. If you do, transform this creature."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.MayPay(ManaCost.parse("{2}{B}{B}"), Effects.Transform(EffectTarget.Self))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "114"
        artist = "Slawomir Maniak"
        imageUri = "https://cards.scryfall.io/normal/front/8/8/88db324f-11f1-43d3-a897-f4e3caf8d642.jpg?1783940956"
    }
}

private val StalkingVampire = card("Stalking Vampire") {
    manaCost = ""
    colorIdentity = "B"
    colorIndicator = "B"
    typeLine = "Creature — Vampire"
    power = 5
    toughness = 5
    oracleText = "At the beginning of your upkeep, you may pay {2}{B}{B}. If you do, transform this creature."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.MayPay(ManaCost.parse("{2}{B}{B}"), Effects.Transform(EffectTarget.Self))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "114"
        artist = "Slawomir Maniak"
        imageUri = "https://cards.scryfall.io/normal/back/8/8/88db324f-11f1-43d3-a897-f4e3caf8d642.jpg?1783940956"
    }
}

val ScreechingBat: CardDefinition = CardDefinition.doubleFacedCreature(ScreechingBatFront, StalkingVampire)
