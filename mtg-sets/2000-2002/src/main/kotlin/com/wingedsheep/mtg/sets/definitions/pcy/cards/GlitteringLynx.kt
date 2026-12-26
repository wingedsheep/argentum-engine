package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GlitteringLynx = card("Glittering Lynx") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Creature — Cat"
    power = 1
    toughness = 1
    oracleText = "Prevent all damage that would be dealt to this creature.\n" +
        "{2}: Until end of turn, this creature loses \"Prevent all damage that would be dealt to this " +
        "creature.\" Any player may activate this ability."

    flags(AbilityFlag.PREVENT_ALL_DAMAGE_TO_SELF)

    activatedAbility {
        cost = Costs.Mana("{2}")
        effect = Effects.RemoveKeyword(AbilityFlag.PREVENT_ALL_DAMAGE_TO_SELF, EffectTarget.Self)
        restrictions = listOf(ActivationRestriction.AnyPlayerMay)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "11"
        artist = "Dan Frazier"
        imageUri = "https://cards.scryfall.io/normal/front/a/3/a3f26c7e-c525-4191-a542-b81343ae95bb.jpg?1783945798"
    }
}
