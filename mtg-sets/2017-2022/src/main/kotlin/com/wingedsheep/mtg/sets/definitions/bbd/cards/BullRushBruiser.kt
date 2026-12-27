package com.wingedsheep.mtg.sets.definitions.bbd.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BullRushBruiser = card("Bull-Rush Bruiser") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Minotaur Warrior"
    power = 4
    toughness = 3
    oracleText = "Whenever this creature attacks, if your team controls another Warrior, this creature gains first strike until end of turn."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        interveningIf = Conditions.CompareAmounts(
            DynamicAmounts.battlefield(Player.Each, GameObjectFilter.Permanent.withSubtype(Subtype.WARRIOR).yourTeamControls().notSourceItself()).count(),
            ComparisonOperator.GT, 0
        )
        effect = Effects.GrantKeyword(Keyword.FIRST_STRIKE, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "57"
        artist = "Sam Rowan"
        flavorText = "There will always be a spot at Valor's Reach for headlong violence."
        imageUri = "https://cards.scryfall.io/normal/front/f/0/f0270fed-4591-4111-a95f-91d4a0ab0d14.jpg?1783934859"
        ruling("2018-06-08", "Whether your team controls another Warrior is checked as Bull-Rush Bruiser’s triggered ability triggers and again as it resolves. Once it gains first strike this way, it won’t lose it, even if your team loses its other Warriors.")
    }
}
