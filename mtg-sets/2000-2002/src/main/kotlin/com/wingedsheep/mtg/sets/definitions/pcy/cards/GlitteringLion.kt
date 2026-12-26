package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GlitteringLion = card("Glittering Lion") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Cat"
    power = 2
    toughness = 2
    oracleText = "Prevent all damage that would be dealt to this creature.\n" +
        "{3}: Until end of turn, this creature loses \"Prevent all damage that would be dealt to this " +
        "creature.\" Any player may activate this ability."

    flags(AbilityFlag.PREVENT_ALL_DAMAGE_TO_SELF)

    activatedAbility {
        cost = Costs.Mana("{3}")
        effect = Effects.RemoveKeyword(AbilityFlag.PREVENT_ALL_DAMAGE_TO_SELF, EffectTarget.Self)
        restrictions = listOf(ActivationRestriction.AnyPlayerMay)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "10"
        artist = "Don Hazeltine"
        imageUri = "https://cards.scryfall.io/normal/front/a/b/ab4be296-33a6-46b1-9748-5b0d335f40ee.jpg?1783945797"
    }
}
