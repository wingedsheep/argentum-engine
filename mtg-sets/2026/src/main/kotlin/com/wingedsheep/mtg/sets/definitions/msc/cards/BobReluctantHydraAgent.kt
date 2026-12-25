package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.AttackPredicate
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BobReluctantHydraAgent = card("Bob, Reluctant HYDRA Agent") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Human Coward Villain"
    power = 2
    toughness = 2
    oracleText = "Whenever Bob attacks alone, return him to his owner's hand. If you do, each opponent loses 2 life " +
        "and you gain 2 life."

    triggeredAbility {
        trigger = Triggers.self.attacks(setOf(AttackPredicate.Alone))
        effect = Effects.IfYouDo(
            action = Effects.ReturnToHand(EffectTarget.Self),
            then = Effects.LoseLife(2, EffectTarget.PlayerRef(Player.EachOpponent)) then Effects.GainLife(2)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "649"
        artist = "Mintautas Šukys"
        flavorText = "\"I mainly joined up for the benefits . . .\""
        imageUri = "https://cards.scryfall.io/normal/front/4/2/423c5752-b634-44a9-82b3-2dd1045e4d90.jpg?1783903064"
    }
}
