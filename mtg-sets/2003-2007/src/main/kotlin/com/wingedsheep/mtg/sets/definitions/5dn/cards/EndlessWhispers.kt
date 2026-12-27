package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val EndlessWhispers = card("Endless Whispers") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "Each creature has \"When this creature dies, choose target opponent. That player puts this card " +
        "from its owner's graveyard onto the battlefield under their control at the beginning of the next " +
        "end step.\""

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = grantedTriggeredAbility {
                trigger = Triggers.self.dies()
                val opponent = target(Targets.Opponent)
                effect = Effects.CreateDelayedTrigger(
                    step = Step.END,
                    effect = Effects.Move(
                        target = EffectTarget.Self,
                        fromZone = Zone.GRAVEYARD,
                        destination = Zone.BATTLEFIELD,
                        controllerOverride = opponent
                    )
                )
            },
            filter = GroupFilter.AllCreatures
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "49"
        artist = "Carl Critchlow"
        flavorText = "Those who find death under the black sun's shadow cannot escape its pull."
        imageUri = "https://cards.scryfall.io/normal/front/2/6/266323da-9528-462e-a0a8-6ef2dda5f1ee.jpg?1783944400"
        ruling("2004-12-01", "The creatures have the triggered ability, so each creature’s controller chooses one of their opponents to target.")
    }
}
