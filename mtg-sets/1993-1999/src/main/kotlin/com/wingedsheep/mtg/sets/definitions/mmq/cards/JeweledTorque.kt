package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.GameObjectFilter

val JeweledTorque = card("Jeweled Torque") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "As this artifact enters, choose a color.\n" +
        "Whenever a player casts a spell of the chosen color, you may pay {2}. If you do, you gain 2 life."

    replacementEffect(EntersWithChoice(ChoiceType.COLOR))

    triggeredAbility {
        trigger = Triggers.anyPlayer.casts(GameObjectFilter.Any.sharingChosenColorWithSource())
        effect = Effects.MayPay(ManaCost.parse("{2}"), Effects.GainLife(2))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "301"
        artist = "Mark Zug"
        imageUri = "https://cards.scryfall.io/normal/front/e/a/eab076bc-e4c3-42a1-b701-9bc49bcc3cdd.jpg?1783945912"
    }
}
