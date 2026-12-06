package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Kor Hookmaster
 * {2}{W}
 * Creature — Kor Soldier
 * 2/2
 *
 * When this creature enters, tap target creature an opponent controls. That creature doesn't untap during its controller's next untap step.
 */
val KorHookmaster = card("Kor Hookmaster") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Kor Soldier"
    power = 2
    toughness = 2
    oracleText = "When this creature enters, tap target creature an opponent controls. That creature doesn't untap during its controller's next untap step."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.CreatureOpponentControls)
        effect = Effects.Tap(t) then Effects.GrantKeyword(
            AbilityFlag.DOESNT_UNTAP,
            t,
            Duration.UntilAfterAffectedControllersNextUntap(),
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "20"
        artist = "Wayne Reynolds"
        flavorText = "\"For us, a rope represents the ties that bind the kor. For you, it's more literal.\""
        imageUri = "https://cards.scryfall.io/normal/front/6/8/68ad3199-c202-4b71-8a36-53547e70c39b.jpg?1783942172"
    }
}
