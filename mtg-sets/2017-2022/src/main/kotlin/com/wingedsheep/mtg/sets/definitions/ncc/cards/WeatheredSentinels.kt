package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CanAttackDespiteDefender
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val WeatheredSentinels = card("Weathered Sentinels") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Wall"
    power = 2
    toughness = 5
    oracleText = "Defender, reach, vigilance, trample\n" +
        "This creature can attack players who attacked you during their last turn as though it didn't have " +
        "defender.\n" +
        "Whenever this creature attacks, it gets +3/+3 and gains indestructible until end of turn."

    keywords(Keyword.DEFENDER, Keyword.REACH, Keyword.VIGILANCE, Keyword.TRAMPLE)

    staticAbility {
        ability = CanAttackDespiteDefender(
            condition = Conditions.PlayerAttackedDuringLastTurn(Player.DefendingPlayer)
        )
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.ModifyStats(3, 3, EffectTarget.Self) then
            Effects.GrantKeyword(Keyword.INDESTRUCTIBLE, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "85"
        artist = "Jakub Kasper"
        imageUri = "https://cards.scryfall.io/normal/front/e/a/ead6a871-43e1-4ebb-a685-e6fdc39aa5cc.jpg?1783923344"
    }
}
