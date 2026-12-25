package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PitSpawn = card("Pit Spawn") {
    manaCost = "{4}{B}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Demon"
    power = 6
    toughness = 4
    oracleText = "First strike\n" +
        "At the beginning of your upkeep, sacrifice this creature unless you pay {B}{B}.\n" +
        "Whenever this creature deals damage to a creature, exile that creature."

    keywords(Keyword.FIRST_STRIKE)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.PayOrSuffer(Costs.pay.Mana("{B}{B}"), Effects.SacrificeTarget(EffectTarget.Self))
    }

    triggeredAbility {
        trigger = Triggers.self.dealsDamage(Recipient.AnyCreature)
        effect = Effects.Exile(EffectTarget.TriggeringEntity)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "70"
        artist = "Thomas M. Baxa"
        imageUri = "https://cards.scryfall.io/normal/front/6/6/669ad60b-4053-4f07-9072-52e6ff65b4e3.jpg?1783946515"
        ruling("2004-10-04", "Since this card has First Strike it will often deal damage during first strike damage dealing and its ability will exile the creature it damages before that creature can deal damage back.")
    }
}
