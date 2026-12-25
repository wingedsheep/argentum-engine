package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ApesOfRath = card("Apes of Rath") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Ape"
    power = 5
    toughness = 4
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
        collectorNumber = "214"
        artist = "Jeff Laubenstein"
        flavorText = "Monkeys three, monkeys through."
        imageUri = "https://cards.scryfall.io/normal/front/2/5/25eff287-6b53-4e6d-9da2-d80d05bb8c51.jpg?1783946622"
    }
}
