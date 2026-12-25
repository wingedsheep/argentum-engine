package com.wingedsheep.mtg.sets.definitions.bbd.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BrambleSovereign = card("Bramble Sovereign") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Dryad"
    power = 4
    toughness = 4
    oracleText = "Whenever another nontoken creature enters, you may pay {1}{G}. If you do, that creature's " +
        "controller creates a token that's a copy of that creature."

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature.nontoken()).enters()
        effect = Effects.MayPay(ManaCost.parse("{1}{G}"), Effects.CreateTokenCopyOfTarget(EffectTarget.TriggeringEntity, controller = EffectTarget.ControllerOfTriggeringEntity))
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "65"
        artist = "Lucas Graciano"
        flavorText = "\"Within this grove, you belong to me.\""
        imageUri = "https://cards.scryfall.io/normal/front/c/c/cc2d644f-6fb9-406b-ba57-a9b3d1c9646b.jpg?1783934855"
        ruling("2018-06-08", "The token copies exactly what is printed on the creature and nothing else (unless that creature is copying something else; see below). It doesn't copy whether that creature is tapped or untapped, whether it has any counters on it or Auras and/or Equipment attached to it, or any non-copy effects that changed its power, toughness, types, color, and so on.")
        ruling("2018-06-08", "If the copied creature has {X} in its mana cost, X is 0.")
        ruling("2018-06-08", "If the entering creature leaves the battlefield before Bramble Sovereign's ability resolves, use that creature's last known existence on the battlefield to determine the token's characteristics.")
        ruling("2018-06-08", "If the copied creature is copying something else, the token enters the battlefield as whatever that creature is copying.")
        ruling("2018-06-08", "While resolving the triggered ability of Bramble Sovereign, you can't pay {1}{G} multiple times to have a player create more tokens.")
        ruling("2018-06-08", "Any enters-the-battlefield abilities of the copied creature will trigger when the token enters the battlefield. Any “As [this creature] enters the battlefield” or “[This creature] enters the battlefield with” abilities of the copied creature will also work.")
    }
}
