package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SpectralBears = card("Spectral Bears") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Bear Spirit"
    power = 3
    toughness = 3
    oracleText = "Whenever this creature attacks, if defending player controls no black nontoken permanents, it " +
        "doesn't untap during your next untap step."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        interveningIf = Conditions.CompareAmounts(
            DynamicAmounts.count(
                Player.DefendingPlayer, Zone.BATTLEFIELD, GameObjectFilter.Permanent.nontoken().withColor(Color.BLACK)
            ),
            ComparisonOperator.EQ, 0
        )
        effect = Effects.SkipUntap(
            EffectTarget.Controller, GameObjectFilter.Any.sourceItself(), lockedAtResolution = true
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "98"
        artist = "Pat Lewis"
        flavorText = "\"I hear there are Bears—or spirits—that guard caravans passing through the forest.\"\n—Gulsen, Abbey Matron"
        imageUri = "https://cards.scryfall.io/normal/front/7/e/7e13875f-f745-4afd-a830-33df9576dce8.jpg?1783947277"
        ruling("2008-08-01", "The checks for black cards is made both at the time you declare attackers and as the ability resolves. If there are any at the time attackers are declared, it won’t trigger at all. If there are any at the time it resolves, the ability will do nothing.")
    }
}
