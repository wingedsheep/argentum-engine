package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Retromancer = card("Retromancer") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Lizard Shaman"
    power = 3
    toughness = 3
    oracleText = "Whenever this creature becomes the target of a spell or ability, this creature deals 3 damage to " +
        "that spell or ability's controller."

    triggeredAbility {
        trigger = Triggers.self.becomesTarget()
        effect = Effects.DealDamage(3, EffectTarget.PlayerRef(Player.ControllerOfCause))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "209"
        artist = "Robh Ruppel"
        flavorText = "\"If one harm us, strike them in return. So sayeth the bey.\""
        imageUri = "https://cards.scryfall.io/normal/front/e/9/e9fbf63d-7106-47d5-97c3-4596d8239925.jpg?1783946325"
    }
}
