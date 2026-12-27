package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.AnyTarget

val FieryJustice = card("Fiery Justice") {
    manaCost = "{R}{G}{W}"
    colorIdentity = "WRG"
    typeLine = "Sorcery"
    oracleText = "Fiery Justice deals 5 damage divided as you choose among any number of targets. Target opponent " +
        "gains 5 life."

    spell {
        val damaged = targets(AnyTarget(count = 5, minCount = 0, optional = true))
        val opponent = target(Targets.Opponent)
        effect = Effects.DividedDamage(total = 5, minTargets = 0, maxTargets = 5, among = damaged) then
            Effects.GainLife(5, opponent)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "288"
        artist = "Melissa A. Benson"
        flavorText = "\"The fire of justice burns like nothing else.\"\n—Lovisa Coldeyes, Balduvian Chieftain"
        imageUri = "https://cards.scryfall.io/normal/front/8/9/8965ce61-0522-4f77-a82d-89441d1ba867.jpg?1783947467"
        ruling("2017-03-14", "You choose how many targets Fiery Justice has and how the damage is divided as you cast it. Each target for its damage-dealing effect must receive at least 1 damage.")
        ruling("2017-03-14", "If some (but not all) of the targets become illegal, the original division of damage still applies, but no damage is dealt to illegal targets. If all targets become illegal, including the target opponent for the life-gaining effect, Fiery Justice doesn't resolve. If each target for the damage-dealing effect becomes illegal while the target for the life-gaining effect remains legal, that player gains 5 life even though no damage is dealt.")
        ruling("2017-03-14", "The target opponent for the life-gaining effect may also be a target for the damage-dealing effect. If this happens and the damage brings that player's life total to 0 or less, the life-gaining effect will raise their life total above 0 again before the player would lose the game.")
    }
}
