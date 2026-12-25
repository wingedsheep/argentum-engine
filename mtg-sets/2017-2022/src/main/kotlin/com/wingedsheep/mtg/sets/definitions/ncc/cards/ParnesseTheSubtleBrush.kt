package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.WardCost
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ParnesseTheSubtleBrush = card("Parnesse, the Subtle Brush") {
    manaCost = "{2}{U}{B}{R}"
    colorIdentity = "UBR"
    typeLine = "Legendary Creature — Vampire Wizard"
    power = 4
    toughness = 4
    oracleText = "Whenever you or a permanent you control becomes the target of a spell or ability an opponent " +
        "controls, counter that spell or ability unless that player pays 4 life.\n" +
        "Whenever you copy a spell, up to one target opponent may also copy that spell. They may choose " +
        "new targets for that copy."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Permanent.youControl()).becomesTarget(byOpponent = true, players = Player.You)
        effect = Effects.CounterTargetingSourceUnlessPays(WardCost.Life(4))
    }

    triggeredAbility {
        trigger = Triggers.you.copies()
        val t = target(Targets.Opponent, optional = true)
        effect = Effects.May(
            Effects.CopyTargetSpell(EffectTarget.TriggeringEntity, copier = t.asPlayer),
            decisionMaker = t
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "8"
        artist = "Svetlin Velinov"
        imageUri = "https://cards.scryfall.io/normal/front/3/6/36458554-b8b8-4768-a138-eba615b480af.jpg?1783923379"
    }
}
