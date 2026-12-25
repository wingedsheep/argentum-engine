package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ShireiShizosCaretaker = card("Shirei, Shizo's Caretaker") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Spirit"
    power = 2
    toughness = 2
    oracleText = "Whenever a creature with power 1 or less is put into your graveyard from the battlefield, you may " +
        "return that card to the battlefield at the beginning of the next end step if Shirei is still on " +
        "the battlefield."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.powerAtMost(1).ownedByYou()).dies()
        effect = Effects.CreateDelayedTrigger(
            step = Step.END,
            watchedTarget = EffectTarget.TriggeringEntity,
            effect = Effects.If(
                Conditions.SourceInZone(Zone.BATTLEFIELD),
                Effects.May(Effects.PutOntoBattlefieldFromGraveyard(EffectTarget.TriggeringEntity))
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "81"
        artist = "Wayne Reynolds"
        imageUri = "https://cards.scryfall.io/normal/front/7/d/7db7ced3-08b8-4599-9f44-3c6c8f905c9b.jpg?1783944195"
        ruling("2018-12-07", "Shirei's ability only triggers if the creature's power immediately before leaving the battlefield is 1 or less, regardless of its power in your graveyard.")
        ruling("2018-12-07", "Shirei's ability triggers if a creature you own with power 1 or less dies under another player's control.")
        ruling("2018-12-07", "If Shirei leaves the battlefield and returns to the battlefield after a creature with power 1 or less is put into your graveyard, Shirei is considered a new object. The delayed triggered ability won't return the creature to the battlefield.")
        ruling("2018-12-07", "Shirei's ability can't return any creatures that died before Shirei entered the battlefield.")
    }
}
