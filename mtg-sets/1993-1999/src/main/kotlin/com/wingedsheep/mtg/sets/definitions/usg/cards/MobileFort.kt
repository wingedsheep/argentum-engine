package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MobileFort = card("Mobile Fort") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Wall"
    power = 0
    toughness = 6
    oracleText = "Defender (This creature can't attack.)\n" +
        "{3}: This creature gets +3/-1 until end of turn and can attack this turn as though it didn't have " +
        "defender. Activate only once each turn."

    keywords(Keyword.DEFENDER)

    activatedAbility {
        cost = Costs.Mana("{3}")
        effect = Effects.ModifyStats(3, -1, EffectTarget.Self) then Effects.CanAttackDespiteDefenderThisTurn()
        restrictions = listOf(ActivationRestriction.OncePerTurn)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "303"
        artist = "Mark Tedin"
        imageUri = "https://cards.scryfall.io/normal/front/5/f/5f642246-5b2a-46a6-9236-524a297d7608.jpg?1783946304"
    }
}
