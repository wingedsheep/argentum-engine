package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttackUnless
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player

val LurkingGreenDragon = card("Lurking Green Dragon") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Dragon"
    power = 4
    toughness = 4
    oracleText = "Flying\n" +
        "This creature can't attack unless defending player controls a creature with flying."

    keywords(Keyword.FLYING)

    staticAbility {
        ability = CantAttackUnless(Conditions.CompareAmounts(DynamicAmounts.battlefield(Player.DefendingPlayer, GameObjectFilter.Creature.withKeyword(Keyword.FLYING)).count(), ComparisonOperator.GTE, 1))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "239"
        artist = "Caio Monteiro"
        flavorText = "\"Territorial. Scary. No further notes.\"\n—Volo's field notes"
        imageUri = "https://cards.scryfall.io/normal/front/6/6/66de5a3e-7b08-438b-866e-9fce1a36b243.jpg?1783922710"
        ruling("2022-06-10", "Lurking Green Dragon's second ability applies only while you're declaring attackers. It is not removed from combat if the creature with flying leaves the battlefield, changes controllers, or loses flying after Lurking Green Dragon is declared as an attacker.")
        ruling("2022-06-10", "If a creature attacks a planeswalker, that planeswalker's controller is the defending player.")
    }
}
