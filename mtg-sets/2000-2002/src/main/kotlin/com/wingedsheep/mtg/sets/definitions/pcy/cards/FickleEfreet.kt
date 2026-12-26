package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FickleEfreet = card("Fickle Efreet") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Efreet"
    power = 5
    toughness = 2
    oracleText = "Whenever this creature attacks or blocks, flip a coin at end of combat. If you lose the flip, an " +
        "opponent gains control of this creature."

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.attacks(), Triggers.self.blocks())
        effect = Effects.CreateDelayedTrigger(
            step = Step.END_COMBAT,
            effect = Effects.FlipCoin(
                lostEffect = Effects.ChooseOpponent() then Effects.GiveControl(
                    EffectTarget.Self, EffectTarget.PlayerRef(Player.ChosenOpponent)
                )
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "89"
        artist = "Dave Dorman"
        flavorText = "Flame chooses its own course."
        imageUri = "https://cards.scryfall.io/normal/front/c/a/ca6d047a-f3dc-4c34-9679-fb76037e4044.jpg?1783945778"
    }
}
