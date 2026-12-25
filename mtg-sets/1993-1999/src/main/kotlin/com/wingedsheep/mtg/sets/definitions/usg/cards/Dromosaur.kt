package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Dromosaur = card("Dromosaur") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Dinosaur"
    power = 2
    toughness = 3
    oracleText = "Whenever this creature blocks or becomes blocked, it gets +2/-2 until end of turn."

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.blocks(), Triggers.self.becomesBlocked())
        effect = Effects.ModifyStats(2, -2, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "182"
        artist = "Ciruelo"
        flavorText = "They say dromosaurs are frightened of dogs, even little ones. There are no dogs in Shiv. Not even little ones."
        imageUri = "https://cards.scryfall.io/normal/front/6/5/65de0b43-64df-44dc-850c-25f48d6ab53b.jpg?1783946332"
        ruling("2004-10-04", "If it manages to block or become blocked more than once in a turn, it can get the bonus twice.")
        ruling("2004-10-04", "Switching blockers will not re-trigger this since it only triggers on becoming blocked and switching does not unblock and reblock it.")
    }
}
