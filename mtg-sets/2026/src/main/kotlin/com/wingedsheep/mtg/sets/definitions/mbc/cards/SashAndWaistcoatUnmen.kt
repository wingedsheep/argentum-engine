package com.wingedsheep.mtg.sets.definitions.mbc.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SashAndWaistcoatUnmen = card("Sash and Waistcoat, Unmen") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Insect Rogue"
    power = 2
    toughness = 2
    oracleText = "Whenever a face-down creature attacks one of your opponents, it can't be blocked this combat.\n" +
        "{3}: Manifest the top card of your library. Any player may activate this ability but only as a " +
        "sorcery. (To manifest a card, put it onto the battlefield face down as a 2/2 creature. Turn it " +
        "face up any time for its mana cost if it's a creature card.)"

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.faceDown().attackingAnOpponent()).attacks()
        effect = Effects.GrantKeyword(AbilityFlag.CANT_BE_BLOCKED, EffectTarget.TriggeringEntity, Duration.EndOfCombat)
    }

    activatedAbility {
        cost = Costs.Mana("{3}")
        effect = Patterns.Library.manifest()
        timing = TimingRule.SorcerySpeed
        restrictions = listOf(ActivationRestriction.AnyPlayerMay)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "11"
        artist = "Filipe Pagliuso"
        imageUri = "https://cards.scryfall.io/normal/front/7/e/7ee28c45-01c4-4f15-83d5-ede29f05a256.jpg?1796744340"
    }
}
