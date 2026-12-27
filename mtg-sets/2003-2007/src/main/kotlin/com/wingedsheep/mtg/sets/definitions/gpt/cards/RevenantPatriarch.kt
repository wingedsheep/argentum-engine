package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.core.TurnPart
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBlock

val RevenantPatriarch = card("Revenant Patriarch") {
    manaCost = "{4}{B}"
    colorIdentity = "WB"
    typeLine = "Creature — Spirit"
    power = 4
    toughness = 3
    oracleText = "When this creature enters, if {W} was spent to cast it, target player skips their next combat phase.\n" +
        "This creature can't block."

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.ManaSpentToCastIncludes(requiredWhite = 1)
        val player = target(Targets.Player)
        effect = Effects.SkipNextStepOrPhase(TurnPart.COMBAT_PHASE, player)
    }

    staticAbility {
        ability = CantBlock()
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "59"
        artist = "Nick Percival"
        flavorText = "\"The Golgari raise the bodies of their dead to serve. We raise the spirits of our dead to lead.\""
        imageUri = "https://cards.scryfall.io/normal/front/c/7/c71b7b73-567a-4291-bf60-f17c1fe55de6.jpg"
    }
}
