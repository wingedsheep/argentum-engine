package com.wingedsheep.mtg.sets.definitions.ulg.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TetheredSkirge = card("Tethered Skirge") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Phyrexian Imp"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "Whenever this creature becomes the target of a spell or ability, you lose 1 life."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.becomesTarget()
        effect = Effects.LoseLife(1, EffectTarget.Controller)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "70"
        artist = "Brian Snõddy"
        flavorText = "It bites the hand that leads it."
        imageUri = "https://cards.scryfall.io/normal/front/0/a/0ab1d02c-5d9d-4436-af3b-fb7190c1c028.jpg?1783946238"
    }
}
