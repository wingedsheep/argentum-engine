package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.VariantEffects
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val MyLaughterEchoes = card("My Laughter Echoes") {
    colorIdentity = ""
    typeLine = "Ongoing Scheme"
    oracleText = "(An ongoing scheme remains face up until it's abandoned.)\nWhenever you set a non-ongoing scheme in motion, you may abandon this scheme. If you do, set that scheme in motion again."

    triggeredAbility {
        trigger = VariantTriggers.nonOngoingSchemeSetInMotion()
        effect = Effects.If(
            Conditions.SourceInZone(Zone.COMMAND),
            Effects.May(VariantEffects.abandonScheme() then VariantEffects.repeatScheme())
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "344"
        artist = "Richard Kane Ferguson"
        imageUri = "https://cards.scryfall.io/normal/front/2/b/2b51cbac-c506-461b-9e9d-ec2616677825.jpg?1783909549"
        ruling("2017-06-13", "You may resolve the new non-ongoing scheme's triggered ability before you decide whether or not to set it in motion again.")
    }
}
