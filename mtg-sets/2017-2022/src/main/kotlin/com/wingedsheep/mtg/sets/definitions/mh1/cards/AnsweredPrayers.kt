package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val AnsweredPrayers = card("Answered Prayers") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Whenever a creature you control enters, you gain 1 life. If this enchantment isn't a creature, it becomes a 3/3 Angel creature with flying in addition to its other types until end of turn."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl()).enters()
        effect = Effects.GainLife(1) then Effects.If(
            Conditions.Not(Conditions.SourceMatches(GameObjectFilter.Creature)),
            Effects.BecomeCreature(
                power = 3, toughness = 3,
                creatureTypes = setOf("Angel"), keywords = setOf(Keyword.FLYING)
            )
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "2"
        artist = "Seb McKinnon"
        flavorText = "Angels cannot ignore pious pleas."
        imageUri = "https://cards.scryfall.io/normal/front/1/7/175b6e34-9cb3-4c8d-9cc0-960082a9ee71.jpg?1783933167"
        ruling("2019-06-14", "If Answered Prayers becomes a creature but you haven’t controlled it continuously since your most recent turn began, you won’t be able to attack with it.")
        ruling("2019-06-14", "Once Answered Prayers becomes a creature, you’ll still gain life whenever a creature enters the battlefield under your control.")
    }
}
