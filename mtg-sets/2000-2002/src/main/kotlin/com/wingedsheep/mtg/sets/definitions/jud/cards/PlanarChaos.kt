package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PlanarChaos = card("Planar Chaos") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, flip a coin. If you lose the flip, sacrifice this enchantment.\n" +
        "Whenever a player casts a spell, that player flips a coin. If they lose the flip, counter that spell."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.FlipCoin(lostEffect = Effects.SacrificeTarget(EffectTarget.Self))
    }

    triggeredAbility {
        trigger = Triggers.anyPlayer.casts()
        effect = Effects.FlipCoin(
            flipper = EffectTarget.PlayerRef(Player.TriggeringPlayer),
            lostEffect = Effects.CounterTriggeringSpell(),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "97"
        artist = "Ron Spencer"
        imageUri = "https://cards.scryfall.io/normal/front/5/d/5dae5e16-d2fc-488c-9c53-d35c377d6a00.jpg"
    }
}
