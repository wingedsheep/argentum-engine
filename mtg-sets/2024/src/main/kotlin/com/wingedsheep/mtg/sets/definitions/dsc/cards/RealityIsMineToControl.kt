package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.VariantEffects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RealityIsMineToControl = card("Reality Is Mine to Control") {
    colorIdentity = ""
    typeLine = "Ongoing Scheme"
    oracleText = "(An ongoing scheme remains face up until it's abandoned.)\nWhenever you cast a spell, you may abandon this scheme. If you do, copy that spell, and you may choose new targets for the copy. (A copy of a permanent spell becomes a token.)"

    triggeredAbility {
        trigger = Triggers.you.casts()
        effect = Effects.If(
            Conditions.SourceInZone(Zone.COMMAND),
            Effects.May(VariantEffects.abandonScheme() then Effects.CopyTargetSpell(EffectTarget.TriggeringEntity))
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "354"
        artist = "Valera Lutfullina"
        imageUri = "https://cards.scryfall.io/normal/front/f/7/f7a4e365-922c-4499-a865-a37c73f96962.jpg?1783909530"
        ruling("2024-09-20", "If the spell that's copied is modal (that is, it says \"Choose one —\" or the like), the copy will have the same mode or modes. You can't choose different ones.")
        ruling("2024-09-20", "You can't choose to pay any additional costs for the copy. However, effects based on any additional costs that were paid for the original spell are copied as though those same costs were paid for the copy too.")
        ruling("2024-09-20", "As a copy of a permanent spell resolves, it's put onto the battlefield as a token rather than putting a copy of the spell onto the battlefield. The rules that apply to a permanent spell becoming a permanent apply to a copy of a spell becoming a token.")
        ruling("2024-09-20", "The copy will have the same targets as the spell it's copying unless you choose new ones. You may change any number of the targets, including all of them or none of them. The new targets must be legal.")
        ruling("2024-09-20", "The token that a resolving copy of a permanent spell becomes isn't \"created\". Abilities that refer to a token being created won't interact with the copy resolving.")
        ruling("2024-09-20", "If the spell that's copied has an X whose value was determined as it was cast, the copy will have the same value of X.")
        ruling("2024-09-20", "The triggered ability and the copy it creates will resolve before the spell that caused it to trigger. They resolve even if that spell is countered.")
    }
}
