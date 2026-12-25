package com.wingedsheep.mtg.sets.definitions.lcc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BronzebeakForagers = card("Bronzebeak Foragers") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Dinosaur"
    power = 3
    toughness = 4
    oracleText = "When this creature enters, for each opponent, exile up to one target nonland permanent that " +
        "player controls until this creature leaves the battlefield.\n" +
        "{X}{W}: Put target card with mana value X exiled with this creature into its owner's graveyard. " +
        "You gain X life."

    triggeredAbility {
        trigger = Triggers.self.enters()
        targets(
            TargetFilter.NonlandPermanentOpponentControls,
            optional = true,
            dynamicMaxCount = DynamicAmounts.playerCount(),
            differentControllers = true
        )
        effect = Effects.ForEachTarget(Effects.MoveUntilSourceLeaves(EffectTarget.ContextTarget(0), Zone.EXILE))
    }

    activatedAbility {
        cost = Costs.Mana("{X}{W}")
        val t = target(TargetFilter(GameObjectFilter.Any.exiledWithSource().manaValueEqualsX(), zone = Zone.EXILE))
        effect = Effects.Move(t, Zone.GRAVEYARD, fromZone = Zone.EXILE) then Effects.GainLife(DynamicAmounts.xValue())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "37"
        artist = "Brian Valeza"
        imageUri = "https://cards.scryfall.io/normal/front/3/7/37730957-0483-49b7-9fe0-aff7c45f5d03.jpg?1783913923"
        ruling("2023-11-10", "If Bronzebeak Foragers leaves the battlefield before its first ability resolves, none of the target permanents will be exiled.")
        ruling("2023-11-10", "Auras attached to the exiled permanents will be put into their owners' graveyards. Any Equipment will become unattached and remain on the battlefield. Any counters on the exiled permanents will cease to exist. When the cards return to the battlefield, they will be new objects with no connections to the cards that were exiled.")
        ruling("2023-11-10", "If a token is exiled this way, it will cease to exist and won't return to the battlefield.")
        ruling("2023-11-10", "If an exiled permanent card leaves exile, perhaps because of Bronzebeak Foragers's last ability, it won't return to the battlefield after Bronzebeak Foragers leaves the battlefield.")
    }
}
