package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import com.wingedsheep.sdk.scripting.effects.Mode
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val VisionSynthezoidAvenger = card("Vision, Synthezoid Avenger") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Legendary Artifact Creature — Robot Hero"
    power = 3
    toughness = 3
    oracleText = "Flying\n" +
        "Whenever a player casts a spell, if it isn't that player's turn, choose one —\n" +
        "• Put a +1/+1 counter on Vision.\n" +
        "• Vision phases out. (Treat him and anything attached to him as though they don't exist until " +
        "your next turn.)"

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.anyPlayer.casts()
        interveningIf = Conditions.Not(Conditions.IsPlayersTurn(Player.TriggeringPlayer))
        effect = ModalEffect.chooseOne(
            Mode.noTarget(Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)),
            Mode.noTarget(Effects.PhaseOut(EffectTarget.Self))
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "119"
        artist = "Mark Spears"
        imageUri = "https://cards.scryfall.io/normal/front/f/7/f7007b77-84ec-4391-b279-8c188dd569d0.jpg?1783903252"
    }
}
