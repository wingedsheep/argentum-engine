package com.wingedsheep.mtg.sets.definitions.c18.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val NestingDragon = card("Nesting Dragon") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Dragon"
    power = 5
    toughness = 4
    val landfall = "Landfall — Whenever a land you control enters, create a 0/2 red Dragon Egg creature token with " +
        "defender and \"When this token dies, create a 2/2 red Dragon creature token with flying and '{R}: " +
        "This token gets +1/+0 until end of turn.'\""
    oracleText = "Flying\n$landfall"

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Land.youControl()).enters()
        val dragon = Effects.CreateToken(
            power = 2,
            toughness = 2,
            colors = setOf(Color.RED),
            creatureTypes = setOf("Dragon"),
            keywords = setOf(Keyword.FLYING),
            activatedAbilities = listOf(
                grantedActivatedAbility {
                    cost = Costs.Mana("{R}")
                    effect = Effects.ModifyStats(1, 0, EffectTarget.Self)
                    description = "{R}: This token gets +1/+0 until end of turn."
                }
            ),
            imageUri = "https://cards.scryfall.io/normal/front/5/a/5afb55d9-0852-4fe5-8e3b-330714d4c245.jpg?1783934355"
        )
        effect = Effects.CreateToken(
            power = 0,
            toughness = 2,
            colors = setOf(Color.RED),
            creatureTypes = setOf("Dragon", "Egg"),
            keywords = setOf(Keyword.DEFENDER),
            triggeredAbilities = listOf(
                TriggeredAbility.create(trigger = Triggers.self.dies(), effect = dragon)
            ),
            imageUri = "https://cards.scryfall.io/normal/front/0/e/0e80f154-9409-40fa-a564-6fc296498d80.jpg?1783934357"
        )
        description = landfall
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "24"
        artist = "Jehan Choo"
        imageUri = "https://cards.scryfall.io/normal/front/8/b/8b027eb1-9010-4700-a941-fa024a688d3e.jpg?1783934336"
    }
}
