package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val StiltManToweringTerror = card("Stilt-Man, Towering Terror") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human Rogue Villain"
    power = 4
    toughness = 2
    oracleText = "Reach\n" +
        "Whenever one or more Villains you control deal combat damage to a player, gain control of target " +
        "noncreature, nonland permanent that player controls until the end of your next turn. It gains " +
        "\"This permanent can't be sacrificed\" until the end of your next turn."

    keywords(Keyword.REACH)

    triggeredAbility {
        trigger = Triggers.oneOrMore(GameObjectFilter.Creature.withSubtype("Villain")).dealCombatDamageToAPlayer()
        val t = target(TargetFilter(GameObjectFilter.NonlandPermanent.notCreature().controlledByTriggeringPlayer()))
        effect = Effects.GainControl(t, Duration.EndOfYourNextTurn) then
            Effects.GrantKeyword(AbilityFlag.CANT_BE_SACRIFICED, t, Duration.EndOfYourNextTurn)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "61"
        artist = "Zoltan Boros"
        imageUri = "https://cards.scryfall.io/normal/front/7/f/7ffa820c-ac05-4b3d-a0ec-5cbd3c42ac9c.jpg?1783903279"
    }
}
