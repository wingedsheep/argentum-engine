package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LeadGolem = card("Lead Golem") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Golem"
    power = 3
    toughness = 5
    oracleText = "Whenever this creature attacks, it doesn't untap during its controller's next untap step."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.GrantKeyword(
            AbilityFlag.DOESNT_UNTAP,
            EffectTarget.Self,
            Duration.UntilAfterAffectedControllersNextUntap()
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "306"
        artist = "Hannibal King"
        flavorText = "Slow and heavy swings the club."
        imageUri = "https://cards.scryfall.io/normal/front/d/c/dc9afb9e-eab3-4969-9a44-2c01bf730e68.jpg?1783947043"
    }
}
