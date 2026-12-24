package com.wingedsheep.mtg.sets.definitions.voc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CopyExceptions
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DonalHeraldOfWings = card("Donal, Herald of Wings") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Human Wizard"
    power = 3
    toughness = 3
    oracleText = "Whenever you cast a nonlegendary creature spell with flying, you may copy it, except the copy is " +
        "a 1/1 Spirit in addition to its other types. Do this only once each turn. (The copy becomes a " +
        "token.)"

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Creature.nonlegendary().withKeyword(Keyword.FLYING))
        effectOncePerTurn = true
        effect = Effects.May(
            Effects.CopyTargetSpell(
                target = EffectTarget.TriggeringEntity,
                exceptions = CopyExceptions(
                    addedSubtypes = setOf(Subtype.SPIRIT),
                    powerOverride = 1,
                    toughnessOverride = 1
                ),
                mayChooseNewTargets = false
            )
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "3"
        artist = "Wayne Reynolds"
        flavorText = "He sees a flicker of Avacyn's grace in every wingbeat."
        imageUri = "https://cards.scryfall.io/normal/front/7/0/70cf8d2b-5220-4fe9-b39d-6700f0b27cca.jpg?1783925009"
        ruling("2021-11-19", "If a creature spell is copied, it's put onto the battlefield as a token as the spell resolves rather than putting the copy of the spell onto the battlefield. The rules that apply to a permanent spell becoming a permanent apply to a copy of a spell becoming a token.")
        ruling("2021-11-19", "The copy remembers any decisions that were made for the original spell as it was cast, including values chosen for X in its mana cost and whether any alternative or additional costs were chosen. For example, if the original creature spell had kicker and its kicker cost was paid, the copy will also be kicked.")
        ruling("2021-11-19", "The token that a resolving copy of a spell becomes isn't said to have been “created.”")
    }
}
