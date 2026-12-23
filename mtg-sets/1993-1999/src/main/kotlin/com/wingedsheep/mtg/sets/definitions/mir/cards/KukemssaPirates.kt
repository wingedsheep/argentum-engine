package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KukemssaPirates = card("Kukemssa Pirates") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Pirate"
    power = 2
    toughness = 2
    oracleText = "Whenever this creature attacks and isn't blocked, you may gain control of target artifact " +
        "defending player controls. If you do, this creature assigns no combat damage this turn."

    triggeredAbility {
        trigger = Triggers.self.attacksAndIsntBlocked()
        val artifact = target(TargetFilter.Artifact.defendingPlayerControls())
        effect = Effects.May(
            Effects.GainControl(artifact) then
                Effects.GrantKeyword(AbilityFlag.ASSIGNS_NO_COMBAT_DAMAGE, EffectTarget.Self),
            descriptionOverride = "gain control of that artifact and assign no combat damage this turn"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "71"
        artist = "Jock"
        flavorText = "\". . . pirates gambled with a djinn and lost the thing more dear than gold.\"\n—\"Love Song of Night and Day\""
        imageUri = "https://cards.scryfall.io/normal/front/d/1/d10b5ce7-16c9-48f3-a1da-8a91092d053a.jpg?1783947108"
        ruling("2013-04-15", "An ability that triggers when something “attacks and isn’t blocked” triggers in the declare blockers step after blockers are declared if (1) that creature is attacking and (2) no creatures are declared to block it. It will trigger even if that creature was put onto the battlefield attacking rather than having been declared as an attacker in the declare attackers step.")
    }
}
