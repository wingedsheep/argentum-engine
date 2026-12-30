package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.effects.FeasibilityCheck
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ContractHero = card("Contract Hero") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Mercenary Hero"
    power = 2
    toughness = 3
    oracleText = "When this creature enters, create a Treasure token. (It's an artifact with \"{T}, Sacrifice this " +
        "token: Add one mana of any color.\")\n" +
        "Whenever this creature attacks, you may sacrifice an artifact or discard a card. If you do, this " +
        "creature gets +2/+0 until end of turn."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateTreasure()
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.May(Effects.ChooseAction(listOf(
            EffectChoice(
                "Sacrifice an artifact",
                Effects.IfYouDo(
                    action = Effects.SacrificeOwn(filter = GameObjectFilter.Artifact),
                    successCriterion = SuccessCriterion.PermanentsSacrificed,
                    then = Effects.ModifyStats(2, 0, EffectTarget.Self)
                ),
                FeasibilityCheck.ControlsPermanentMatching(filter = GameObjectFilter.Artifact)
            ),
            EffectChoice(
                "Discard a card",
                Patterns.Hand.discardCards(1) then Effects.ModifyStats(2, 0, EffectTarget.Self),
                FeasibilityCheck.HasCardsInZone(zone = Zone.HAND)
            )
        )), descriptionOverride = "You may sacrifice an artifact or discard a card. If you do, this creature " +
            "gets +2/+0 until end of turn.")
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "683"
        artist = "Björn Barends"
        flavorText = "\"Paladin always gets his man.\""
        imageUri = "https://cards.scryfall.io/normal/front/7/8/784af2b7-9f2d-450f-af93-b344fae39e8a.jpg?1783903052"
    }
}
